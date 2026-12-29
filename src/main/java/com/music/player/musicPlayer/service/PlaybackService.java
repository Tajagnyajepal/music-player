package com.music.player.musicPlayer.service;

import com.music.player.musicPlayer.dto.PlaybackRequest;
import com.music.player.musicPlayer.dto.PlaybackResponse;
import com.music.player.musicPlayer.entity.Song;
import com.music.player.musicPlayer.enums.PlaybackStatus;
import com.music.player.musicPlayer.enums.RepeatMode;
import com.music.player.musicPlayer.model.PlaybackStateRedis;
import com.music.player.musicPlayer.repository.SongRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Random;

import static com.music.player.musicPlayer.enums.PlaybackStatus.*;

@Service
public class PlaybackService {

    @Autowired
    QueueRedisService queueRedisService;

    @Autowired
    PlaybackRedisService playbackRedisService;

    @Autowired
    SongRepository songRepository;

    // Get current user's playback state from Redis
    private PlaybackStateRedis getState() {

        PlaybackStateRedis state =
                playbackRedisService.getPlaybackState();

        if (state == null) {
            state = new PlaybackStateRedis();

            state.setStatus(STOPPED.name());
            state.setPositionMs(0L);
            state.setRepeatMode(RepeatMode.OFF.name());
            state.setShuffle(false);
            state.setCurrentQueueIndex(0);
            state.setDuration(0L);

            playbackRedisService.savePlaybackState(state);
        }

        return state;
    }

    private void saveState(PlaybackStateRedis state, Long userId) {
        if (userId == null) {
            playbackRedisService.savePlaybackState(state);
        } else {
            playbackRedisService.savePlaybackState(userId, state);
        }
    }

    // Get current user's queue from Redis
    private List<String> getQueue() {
        return queueRedisService.getQueue();
    }

    // Fetch song details from MySQL
    private Song getSong(Long songId) {
        return songRepository.findWithArtistAndAlbumById(songId)
                .orElseThrow(() -> new RuntimeException("Song not found"));
    }

    // Convert Redis playback state to response
    private PlaybackResponse mapToResponse(
            PlaybackStateRedis state) {

        Song song = null;

        if (state.getCurrentSongId() != null) {
            song = getSong(state.getCurrentSongId());
        }

        PlaybackResponse.PlaybackResponseBuilder response =
                PlaybackResponse.builder()
                        .positionMs(state.getPositionMs())
                        .status(PlaybackStatus.valueOf(state.getStatus()))
                        .repeatMode(RepeatMode.valueOf(state.getRepeatMode()))
                        .shuffle(state.isShuffle())
                        .currentQueueIndex(state.getCurrentQueueIndex());

        if (song != null) {
            response.songName(song.getName())
                    .artistName(song.getArtist() != null
                            ? song.getArtist().getName() : null)
                    .albumName(song.getAlbum() != null
                            ? song.getAlbum().getName() : null)
                    .youtubeVideoId(song.getYoutubeVideoId())
                    .duration(song.getDuration());
        }

        return response.build();
    }

    // Play a particular song from the queue
    public PlaybackResponse play(Long songId) {

        List<String> queue = getQueue();

        int index = queue.indexOf(songId.toString());

        if (index == -1) {
            throw new RuntimeException("Song not found in queue");
        }

        Song song = getSong(songId);

        PlaybackStateRedis state = getState();

        state.setCurrentSongId(song.getId());
        state.setCurrentQueueIndex(index);
        state.setPositionMs(0L);
        state.setStatus(PLAYING.name());
        state.setDuration(song.getDuration());

        playbackRedisService.savePlaybackState(state);

        return mapToResponse(state);
    }

    // Play first song in queue
    public PlaybackResponse play() {

        List<String> queue = getQueue();

        if (queue.isEmpty()) {
            throw new RuntimeException("Queue is empty");
        }

        return play(Long.valueOf(queue.get(0)));
    }

    // Pause
    public PlaybackResponse pause() {

        PlaybackStateRedis state = getState();

        if (!PLAYING.name().equals(state.getStatus())) {
            throw new RuntimeException(
                    "No song is currently playing");
        }

        state.setStatus(PAUSED.name());

        playbackRedisService.savePlaybackState(state);

        return mapToResponse(state);
    }

    // Resume
    public PlaybackResponse resume() {

        PlaybackStateRedis state = getState();

        if (state.getCurrentSongId() == null) {
            throw new RuntimeException("No song selected");
        }

        if (!PAUSED.name().equals(state.getStatus())) {
            throw new RuntimeException("Playback is not paused");
        }

        state.setStatus(PLAYING.name());

        playbackRedisService.savePlaybackState(state);

        return mapToResponse(state);
    }

    // Stop
    public PlaybackResponse stop() {

        PlaybackStateRedis state = getState();

        state.setStatus(STOPPED.name());
        state.setPositionMs(0L);

        playbackRedisService.savePlaybackState(state);

        return mapToResponse(state);
    }

    // Next song
    public PlaybackResponse next() {

        PlaybackStateRedis state = getState();

        List<String> queue = getQueue();

        if (queue.isEmpty()) {
            throw new RuntimeException("Queue is empty");
        }

        return advanceToNext(state, queue);
    }

    // Advance to next song
    private PlaybackResponse advanceToNext(
            PlaybackStateRedis state,
            List<String> queue) {
        return advanceToNext(state, queue, null);
    }

    private PlaybackResponse advanceToNext(
            PlaybackStateRedis state,
            List<String> queue,
            Long userId) {

        if (state.getCurrentSongId() == null) {
            if (userId != null) {
                Long firstSongId = Long.valueOf(queue.get(0));
                Song song = getSong(firstSongId);
                state.setCurrentSongId(firstSongId);
                state.setCurrentQueueIndex(0);
                state.setPositionMs(0L);
                state.setStatus(PLAYING.name());
                state.setDuration(song.getDuration());
                saveState(state, userId);
                return mapToResponse(state);
            }
            return play(Long.valueOf(queue.get(0)));
        }

        int currentIndex =
                queue.indexOf(state.getCurrentSongId().toString());

        if (currentIndex == -1) {
            currentIndex = 0;
        }

        RepeatMode repeatMode =
                RepeatMode.valueOf(state.getRepeatMode());

        // Repeat current song
        if (repeatMode == RepeatMode.ONE) {

            state.setPositionMs(0L);
            state.setStatus(PLAYING.name());

            saveState(state, userId);

            return mapToResponse(state);
        }

        int nextIndex;

        // Shuffle
        if (state.isShuffle() && queue.size() > 1) {

            do {
                nextIndex = new Random().nextInt(queue.size());
            } while (nextIndex == currentIndex);

        } else {
            nextIndex = currentIndex + 1;
        }

        // End of queue
        if (nextIndex >= queue.size()) {

            if (repeatMode == RepeatMode.ALL) {
                nextIndex = 0;
            } else {

                state.setStatus(STOPPED.name());
                state.setPositionMs(0L);

                saveState(state, userId);

                return mapToResponse(state);
            }
        }

        Long nextSongId = Long.valueOf(queue.get(nextIndex));

        Song song = getSong(nextSongId);

        state.setCurrentSongId(nextSongId);
        state.setCurrentQueueIndex(nextIndex);
        state.setPositionMs(0L);
        state.setStatus(PLAYING.name());
        state.setDuration(song.getDuration());

        saveState(state, userId);

        return mapToResponse(state);
    }

    // Previous song
    public PlaybackResponse previous() {

        PlaybackStateRedis state = getState();

        List<String> queue = getQueue();

        if (queue.isEmpty()) {
            throw new RuntimeException("Queue is empty");
        }

        int currentIndex =
                queue.indexOf(state.getCurrentSongId() == null
                        ? null
                        : state.getCurrentSongId().toString());

        if (currentIndex <= 0) {

            if (RepeatMode.valueOf(state.getRepeatMode())
                    == RepeatMode.ALL) {

                currentIndex = queue.size() - 1;

            } else {

                state.setPositionMs(0L);

                playbackRedisService.savePlaybackState(state);

                return mapToResponse(state);
            }

        } else {
            currentIndex--;
        }

        Long previousSongId =
                Long.valueOf(queue.get(currentIndex));

        Song song = getSong(previousSongId);

        state.setCurrentSongId(previousSongId);
        state.setCurrentQueueIndex(currentIndex);
        state.setPositionMs(0L);
        state.setStatus(PLAYING.name());
        song.setDuration(song.getDuration());

        playbackRedisService.savePlaybackState(state);

        return mapToResponse(state);
    }

    // Seek to a particular position
    public PlaybackResponse seek(Long positionMs) {

        PlaybackStateRedis state = getState();

        if (state.getCurrentSongId() == null) {
            throw new RuntimeException("No song selected");
        }

        Song song = getSong(state.getCurrentSongId());

        if (positionMs == null || positionMs < 0 ||
                positionMs > song.getDuration()) {

            throw new RuntimeException(
                    "Invalid playback position");
        }

        state.setPositionMs(positionMs);

        playbackRedisService.savePlaybackState(state);

        return mapToResponse(state);
    }

    // Enable/disable shuffle
    public PlaybackResponse setShuffle(boolean shuffle) {

        PlaybackStateRedis state = getState();

        state.setShuffle(shuffle);

        playbackRedisService.savePlaybackState(state);

        return mapToResponse(state);
    }

    // Set repeat mode
    public PlaybackResponse setRepeatMode(RepeatMode repeatMode) {

        PlaybackStateRedis state = getState();

        state.setRepeatMode(repeatMode.name());

        playbackRedisService.savePlaybackState(state);

        return mapToResponse(state);
    }

    // Get current playback state
    public PlaybackResponse getPlaybackState() {

        return mapToResponse(getState());
    }

    // Update playback state
    public PlaybackResponse updatePlaybackState(
            PlaybackRequest request) {

        PlaybackStateRedis state = getState();

        if (request.getStatus() == null) {
            throw new RuntimeException(
                    "Playback status is required");
        }

        switch (request.getStatus()) {

            case PLAYING:

                if (state.getCurrentSongId() == null) {
                    throw new RuntimeException("No song selected");
                }

                state.setStatus(PLAYING.name());
                break;

            case PAUSED:

                if (!PLAYING.name().equals(state.getStatus())) {
                    throw new RuntimeException("Song is not playing");
                }

                state.setStatus(PAUSED.name());
                break;

            case STOPPED:

                state.setStatus(STOPPED.name());
                state.setPositionMs(0L);
                break;
        }

        playbackRedisService.savePlaybackState(state);

        return mapToResponse(state);
    }

    @Scheduled(fixedRate = 1000)
    public void updatePlaybackProgress() {

        for (String userId : playbackRedisService.getActiveUserIds()) {
            try {
                updatePlaybackProgress(Long.parseLong(userId));
            } catch (NumberFormatException exception) {
                playbackRedisService.removeActiveUserId(userId);
            }
        }
    }

    private void updatePlaybackProgress(Long userId) {

        PlaybackStateRedis state =
                playbackRedisService.getPlaybackState(userId);

        if (state == null) {
            playbackRedisService.removeActiveUser(userId);
            return;
        }

        if (!PLAYING.name().equals(state.getStatus())) {
            playbackRedisService.removeActiveUser(userId);
            return;
        }

        Long duration = state.getDuration();
        Long currentPosition = state.getPositionMs();

        if (duration == null || duration == 0L) {
            return;
        }

        if (currentPosition + 1000 >= duration) {

            List<String> queue = queueRedisService.getQueue(userId);

            if (queue == null || queue.isEmpty()) {

                state.setStatus(STOPPED.name());
                state.setPositionMs(0L);

                playbackRedisService.savePlaybackState(userId, state);

            } else {

                advanceToNext(state, queue, userId);
            }

        } else {

            state.setPositionMs(currentPosition + 1000);

            playbackRedisService.savePlaybackState(userId, state);
        }
    }
}
