package com.music.player.musicPlayer.service;

import com.music.player.musicPlayer.dto.QueueItemResponse;
import com.music.player.musicPlayer.entity.Playlist;
import com.music.player.musicPlayer.entity.PlaylistSong;
import com.music.player.musicPlayer.entity.QueueItem;
import com.music.player.musicPlayer.entity.Song;
import com.music.player.musicPlayer.entity.User;
import com.music.player.musicPlayer.repository.PlaylistRepository;
import com.music.player.musicPlayer.repository.PlaylistSongRepository;
import com.music.player.musicPlayer.repository.QueueItemRepository;
import com.music.player.musicPlayer.repository.SongRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class QueueService {

    @Autowired
    QueueItemRepository queueItemRepository;
    @Autowired
    SongRepository songRepository;
    @Autowired
    PlaylistRepository playlistRepository;
    @Autowired
    PlaylistSongRepository playlistSongRepository;
    @Autowired
    CurrentUserService currentUserService;

    //Add song to queue
    public QueueItemResponse addSongToQueue(String songName) {
        User user = currentUserService.getCurrentUser();
        Song song = songRepository.findByName(songName);
        if (song == null) {
            throw new RuntimeException("Song not found");
        }
        QueueItem queueItem = new QueueItem();
        queueItem.setSong(song);
        queueItem.setUser(user);
        queueItem.setPosition(queueItemRepository.findAllByUser(user).size() + 1);
        return mapToResponse(queueItemRepository.save(queueItem));
    }

    private QueueItemResponse mapToResponse(QueueItem save) {
        return QueueItemResponse.builder()
                .id(save.getId())
                .songName(save.getSong().getName())
                .albumName(save.getSong().getAlbum().getName())
                .position(save.getPosition())
                .artistName(save.getSong().getArtist().getName())
                .build();
    }

    public List<QueueItemResponse> fetchQueue() {
        return queueItemRepository.findAllByUserOrderByPositionAsc(currentUserService.getCurrentUser())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Remove song from queue using QueueItem ID
    @Transactional
    public void removeSongFromQueue(Long queueItemId) {

        User user = currentUserService.getCurrentUser();
        QueueItem queueItem = queueItemRepository.findByIdAndUser(queueItemId, user)
                .orElseThrow(() -> new RuntimeException("Queue item not found"));

        queueItemRepository.delete(queueItem);

        reorderQueue(user);
    }

    // Clear queue
    @Transactional
    public void clearQueue() {
        queueItemRepository.deleteAllByUser(currentUserService.getCurrentUser());
    }

    @Transactional
    public void playPlaylist(String playlistName) {

        User user = currentUserService.getCurrentUser();
        Playlist playlist = playlistRepository.findByNameAndUser(playlistName, user);

        if (playlist == null) {
            throw new RuntimeException("Playlist not found");
        }

        List<PlaylistSong> playlistSongs = playlistSongRepository
                .findByPlaylistOrderByPositionAsc(playlist);

        if (playlistSongs.isEmpty()) {
            throw new RuntimeException("Playlist is empty");
        }

        queueItemRepository.deleteAllByUser(user);

        List<QueueItem> queueItems = new ArrayList<>();

        for (int i = 0; i < playlistSongs.size(); i++) {

            QueueItem queueItem = new QueueItem();
            queueItem.setSong(playlistSongs.get(i).getSong());
            queueItem.setPosition(i + 1);
            queueItem.setUser(user);

            queueItems.add(queueItem);
        }

        queueItemRepository.saveAll(queueItems);
    }

    // Reorder positions after removal
    private void reorderQueue(User user) {

        List<QueueItem> queue = queueItemRepository
                .findAllByUserOrderByPositionAsc(user);

        for (int i = 0; i < queue.size(); i++) {
            queue.get(i).setPosition(i + 1);
        }

        queueItemRepository.saveAll(queue);
    }

    // Move song to a different position
    @Transactional
    public void moveSongInQueue(Long queueItemId, Integer newPosition) {

        User user = currentUserService.getCurrentUser();
        List<QueueItem> queue = queueItemRepository
                .findAllByUserOrderByPositionAsc(user);

        if (newPosition < 1 || newPosition > queue.size()) {
            throw new RuntimeException("Invalid queue position");
        }

        QueueItem item = queue.stream()
                .filter(q -> q.getId().equals(queueItemId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Queue item not found"));

        queue.remove(item);
        queue.add(newPosition - 1, item);

        for (int i = 0; i < queue.size(); i++) {
            queue.get(i).setPosition(i + 1);
        }

        queueItemRepository.saveAll(queue);
    }
}
