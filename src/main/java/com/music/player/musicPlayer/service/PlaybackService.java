package com.music.player.musicPlayer.service;

import com.music.player.musicPlayer.dto.PlaybackRequest;
import com.music.player.musicPlayer.dto.PlaybackResponse;
import com.music.player.musicPlayer.entity.PlaybackState;
import com.music.player.musicPlayer.entity.QueueItem;
import com.music.player.musicPlayer.entity.Song;
import com.music.player.musicPlayer.entity.User;
import com.music.player.musicPlayer.enums.PlaybackStatus;
import com.music.player.musicPlayer.enums.RepeatMode;
import com.music.player.musicPlayer.repository.PlaybackStateRepository;
import com.music.player.musicPlayer.repository.QueueItemRepository;
import com.music.player.musicPlayer.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Random;

import static com.music.player.musicPlayer.enums.PlaybackStatus.*;

@Service
public class PlaybackService {

    @Autowired
    PlaybackStateRepository playbackStateRepository;

    @Autowired
    QueueItemRepository queueItemRepository;

    @Autowired
    UserRepository userRepository;

    @Autowired
    CurrentUserService currentUserService;

    private PlaybackState getState() {
        User user = currentUserService.getCurrentUser();
        return playbackStateRepository.findByUser(user)
                .orElseGet(() -> createState(user));
    }

    private List<QueueItem> getQueue() {
        return queueItemRepository.findAllByUserOrderByPositionAsc(
                currentUserService.getCurrentUser());
    }

    private PlaybackState createState(User user) {
        PlaybackState state = new PlaybackState();
        state.setUser(user);
        state.setStatus(PlaybackStatus.STOPPED);
        state.setPositionMs(0L);
        state.setRepeatMode(RepeatMode.OFF);
        state.setShuffle(false);
        state.setCurrentQueueIndex(0);
        return playbackStateRepository.save(state);
    }

    @Transactional
    public PlaybackResponse play(Long queueItemId) {
        List<QueueItem> queue = getQueue();

        int index = -1;

        for (int i = 0; i < queue.size(); i++) {
            if (queue.get(i).getId().equals(queueItemId)) {
                index = i;
                break;
            }
        }

        if (index == -1) {
            throw new RuntimeException("Song not found in queue");
        }

        PlaybackState state = getState();

        state.setCurrentSong(queue.get(index).getSong());
        state.setCurrentQueueIndex(index);
        state.setPositionMs(0L);
        state.setStatus(PLAYING);

        return mapToResponse(playbackStateRepository.save(state));
    }

    // Convert entity to response
    private PlaybackResponse mapToResponse(PlaybackState state) {

        if (state.getCurrentSong() == null) {
            return PlaybackResponse.builder()
                    .status(state.getStatus())
                    .positionMs(state.getPositionMs())
                    .repeatMode(state.getRepeatMode())
                    .shuffle(state.isShuffle())
                    .currentQueueIndex(state.getCurrentQueueIndex())
                    .build();
        }

        var song = state.getCurrentSong();

        return PlaybackResponse.builder()
                .songName(song.getName())
                .artistName(song.getArtist() != null
                        ? song.getArtist().getName() : null)
                .albumName(song.getAlbum() != null
                        ? song.getAlbum().getName() : null)
                .duration(song.getDuration())
                .positionMs(state.getPositionMs())
                .status(state.getStatus())
                .repeatMode(state.getRepeatMode())
                .shuffle(state.isShuffle())
                .currentQueueIndex(state.getCurrentQueueIndex())
                .build();
    }

    // Play first song in queue
    @Transactional
    public PlaybackResponse play() {

        List<QueueItem> queue = getQueue();

        if (queue.isEmpty()) {
            throw new RuntimeException("Queue is empty");
        }

        return play(queue.get(0).getId());
    }

    // Pause
    public PlaybackResponse pause() {

        PlaybackState state = getState();

        if (state.getStatus() != PLAYING) {
            throw new RuntimeException("No song is currently playing");
        }

        state.setStatus(PlaybackStatus.PAUSED);

        return mapToResponse(playbackStateRepository.save(state));
    }

    // Resume
    public PlaybackResponse resume() {

        PlaybackState state = getState();

        if (state.getCurrentSong() == null) {
            throw new RuntimeException("No song selected");
        }

        if (state.getStatus() != PlaybackStatus.PAUSED) {
            throw new RuntimeException("Playback is not paused");
        }

        state.setStatus(PLAYING);

        return mapToResponse(playbackStateRepository.save(state));
    }

    // Stop
    public PlaybackResponse stop() {

        PlaybackState state = getState();

        state.setStatus(PlaybackStatus.STOPPED);
        state.setPositionMs(0L);

        return mapToResponse(playbackStateRepository.save(state));
    }
    // Next song
    @Transactional
    public PlaybackResponse next() {
        PlaybackState state = getState();
        List<QueueItem> queue = getQueue();
        if (queue.isEmpty()) {
            throw new RuntimeException("Queue is empty");
        }
        return advanceToNext(state, queue);
    }

    private PlaybackResponse advanceToNext(PlaybackState state, List<QueueItem> queue) {
        if (state.getCurrentSong() == null) {
            state.setCurrentSong(queue.get(0).getSong());
            state.setCurrentQueueIndex(0);
            state.setPositionMs(0L);
            state.setStatus(PLAYING);
            return mapToResponse(playbackStateRepository.save(state));
        }

        int currentIndex = state.getCurrentQueueIndex();

        if (state.getRepeatMode() == RepeatMode.ONE) {
            state.setPositionMs(0L);
            state.setStatus(PLAYING);
            return mapToResponse(playbackStateRepository.save(state));
        }

        int nextIndex;

        if (state.isShuffle() && queue.size() > 1) {
            do {
                nextIndex = new Random().nextInt(queue.size());
            } while (nextIndex == currentIndex);
        } else {
            nextIndex = currentIndex + 1;
        }

        if (nextIndex >= queue.size()) {

            if (state.getRepeatMode() == RepeatMode.ALL) {
                nextIndex = 0;
            } else {
                state.setStatus(PlaybackStatus.STOPPED);
                state.setPositionMs(0L);
                return mapToResponse(playbackStateRepository.save(state));
            }
        }

        state.setCurrentSong(queue.get(nextIndex).getSong());
        state.setCurrentQueueIndex(nextIndex);
        state.setPositionMs(0L);
        state.setStatus(PLAYING);

        return mapToResponse(playbackStateRepository.save(state));
    }

    @Transactional
    public PlaybackResponse previous() {

        PlaybackState state = getState();
        List<QueueItem> queue = getQueue();

        if (queue.isEmpty()) {
            throw new RuntimeException("Queue is empty");
        }

        Integer currentIndex = state.getCurrentQueueIndex();

        if (currentIndex == null || currentIndex <= 0) {

            if (state.getRepeatMode() == RepeatMode.ALL) {
                currentIndex = queue.size() - 1;
            } else {
                state.setPositionMs(0L);
                return mapToResponse(
                        playbackStateRepository.save(state));
            }

        } else {
            currentIndex--;
        }

        state.setCurrentSong(queue.get(currentIndex).getSong());
        state.setCurrentQueueIndex(currentIndex);
        state.setPositionMs(0L);
        state.setStatus(PLAYING);

        return mapToResponse(playbackStateRepository.save(state));
    }

    // Seek to a particular position
    public PlaybackResponse seek(Long positionMs) {

        PlaybackState state = getState();

        if (state.getCurrentSong() == null) {
            throw new RuntimeException("No song selected");
        }

        if (positionMs < 0 ||
                positionMs > state.getCurrentSong().getDuration()) {
            throw new RuntimeException("Invalid playback position");
        }

        state.setPositionMs(positionMs);

        return mapToResponse(playbackStateRepository.save(state));
    }

    // Enable/disable shuffle
    public PlaybackResponse setShuffle(boolean shuffle) {

        PlaybackState state = getState();
        state.setShuffle(shuffle);

        return mapToResponse(playbackStateRepository.save(state));
    }

    // Set repeat mode
    public PlaybackResponse setRepeatMode(RepeatMode repeatMode) {

        PlaybackState state = getState();
        state.setRepeatMode(repeatMode);

        return mapToResponse(playbackStateRepository.save(state));
    }

    // Get current playback state
    public PlaybackResponse getPlaybackState() {

        return mapToResponse(getState());
    }

    public PlaybackResponse updatePlaybackState(PlaybackRequest request) {

        PlaybackState state = getState();

        if (request.getStatus() == null) {
            throw new RuntimeException("Playback status is required");
        }

        switch (request.getStatus()) {

            case PLAYING:
                if (state.getCurrentSong() == null) {
                    throw new RuntimeException("No song selected");
                }
                state.setStatus(PLAYING);
                break;

            case PAUSED:
                if (state.getStatus() != PLAYING) {
                    throw new RuntimeException("Song is not playing");
                }
                state.setStatus(PlaybackStatus.PAUSED);
                break;

            case STOPPED:
                state.setStatus(PlaybackStatus.STOPPED);
                state.setPositionMs(0L);
                break;
        }

        return mapToResponse(playbackStateRepository.save(state));
    }

    @Scheduled(fixedRate = 1000)
    @Transactional
    public void updatePlaybackProgress() {
        for (PlaybackState state : playbackStateRepository.findAll()) {
            if (state.getStatus() != PlaybackStatus.PLAYING) {
                continue;
            }
            Song currentSong = state.getCurrentSong();
            if (currentSong == null || currentSong.getDuration() == null) {
                continue;
            }
            Long currentPosition = state.getPositionMs();
            if (currentPosition + 1000 >= currentSong.getDuration()) {
                List<QueueItem> queue = queueItemRepository
                        .findAllByUserOrderByPositionAsc(state.getUser());
                if (queue.isEmpty()) {
                    state.setStatus(PlaybackStatus.STOPPED);
                    state.setPositionMs(0L);
                    playbackStateRepository.save(state);
                } else {
                    advanceToNext(state, queue);
                }
            } else {
                state.setPositionMs(currentPosition + 1000);
                playbackStateRepository.save(state);
            }
        }
    }

}
