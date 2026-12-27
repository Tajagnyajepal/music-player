package com.music.player.musicPlayer.service;

import com.music.player.musicPlayer.entity.Playlist;
import com.music.player.musicPlayer.repository.PlaylistRepository;
import com.music.player.musicPlayer.repository.PlaylistSongRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class QueueRedisService {

    @Autowired
    CurrentUserService currentUserService;

    @Autowired
    StringRedisTemplate redisTemplate;

    @Autowired
    PlaylistRepository playlistRepository;

    @Autowired
    PlaylistSongRepository playlistSongRepository;

    private String getQueueKey() {
        Long userId = currentUserService.getCurrentUser().getId();
        return getQueueKey(userId);
    }

    private String getQueueKey(Long userId) {
        return "music-player:user:" + userId + ":queue";
    }

    public void addSong(Long songId) {
        redisTemplate.opsForList()
                .rightPush(getQueueKey(), songId.toString());
    }

    public List<String> getQueue() {
        return redisTemplate.opsForList()
                .range(getQueueKey(), 0, -1);
    }

    public List<String> getQueue(Long userId) {
        return redisTemplate.opsForList()
                .range(getQueueKey(userId), 0, -1);
    }

    public void removeSong(Long songId) {
        redisTemplate.opsForList()
                .remove(getQueueKey(), 1, songId.toString());
    }

    public void clearQueue() {
        redisTemplate.delete(getQueueKey());
    }

    public Long getQueueSize() {
        return redisTemplate.opsForList().size(getQueueKey());
    }

    public void playPlaylist(String playlistName) {

        Playlist playlist = playlistRepository.findByNameAndUser(
                playlistName,
                currentUserService.getCurrentUser()
        );

        List<String> songIds = playlistSongRepository
                .findByPlaylistOrderByPositionAsc(playlist)
                .stream()
                .map(ps -> ps.getSong().getId().toString())
                .toList();

        if (!songIds.isEmpty()) {
            redisTemplate.opsForList().rightPushAll(
                    getQueueKey(),
                    songIds
            );
        }
    }
}