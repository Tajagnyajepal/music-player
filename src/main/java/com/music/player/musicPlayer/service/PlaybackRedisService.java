package com.music.player.musicPlayer.service;

import com.music.player.musicPlayer.model.PlaybackStateRedis;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Service
public class PlaybackRedisService {

    private static final String ACTIVE_USERS_KEY = "music-player:active-users";

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private CurrentUserService currentUserService;

    private String getPlaybackKey(Long userId) {
        return "music-player:user:" + userId + ":playback";
    }

    public void savePlaybackState(PlaybackStateRedis state) {
        savePlaybackState(currentUserService.getCurrentUser().getId(), state);
    }

    public void savePlaybackState(Long userId, PlaybackStateRedis state) {

        Map<String, String> data = new HashMap<>();

        data.put("currentSongId",
                state.getCurrentSongId() == null ? "" :
                        state.getCurrentSongId().toString());

        data.put("status", state.getStatus());
        data.put("positionMs", state.getPositionMs().toString());
        data.put("duration",
                state.getDuration() == null
                        ? "0L" : state.getDuration().toString());
        data.put("repeatMode", state.getRepeatMode());
        data.put("shuffle", String.valueOf(state.isShuffle()));

        data.put("currentQueueIndex",
                state.getCurrentQueueIndex() == null ? "" :
                        state.getCurrentQueueIndex().toString());

        redisTemplate.opsForHash().putAll(getPlaybackKey(userId), data);
        if ("PLAYING".equals(state.getStatus())) {
            redisTemplate.opsForSet().add(ACTIVE_USERS_KEY, userId.toString());
        } else {
            removeActiveUser(userId);
        }
    }

    public PlaybackStateRedis getPlaybackState() {
        Long userId = currentUserService.getCurrentUser().getId();
        PlaybackStateRedis state = getPlaybackState(userId);
        if (state != null && "PLAYING".equals(state.getStatus())) {
            redisTemplate.opsForSet().add(ACTIVE_USERS_KEY, userId.toString());
        }
        return state;
    }

    public PlaybackStateRedis getPlaybackState(Long userId) {

        Map<Object, Object> data =
                redisTemplate.opsForHash().entries(getPlaybackKey(userId));

        if (data.isEmpty()) {
            return null;
        }

        PlaybackStateRedis state = new PlaybackStateRedis();

        String songId = (String) data.get("currentSongId");
        state.setCurrentSongId(
                songId == null || songId.isEmpty()
                        ? null : Long.valueOf(songId));

        state.setStatus((String) data.get("status"));

        String positionMs = (String) data.get("positionMs");
        state.setPositionMs(
                positionMs == null || positionMs.isEmpty()
                        ? 0L : Long.valueOf(positionMs));

        String duration = (String) data.get("duration");
        state.setDuration(
                duration == null || duration.isEmpty()
                        ? 0L : Long.valueOf(duration));

        state.setRepeatMode((String) data.get("repeatMode"));

                state.setShuffle(
                        Boolean.parseBoolean((String) data.get("shuffle")));

        String queueIndex = (String) data.get("currentQueueIndex");
        state.setCurrentQueueIndex(
                queueIndex == null || queueIndex.isEmpty()
                        ? null : Integer.valueOf(queueIndex));

        return state;
    }

    public void deletePlaybackState() {
        deletePlaybackState(currentUserService.getCurrentUser().getId());
    }

    public void deletePlaybackState(Long userId) {
        redisTemplate.delete(getPlaybackKey(userId));
        removeActiveUser(userId);
    }

    public void removeActiveUser(Long userId) {
        redisTemplate.opsForSet().remove(ACTIVE_USERS_KEY, userId.toString());
    }

    public void removeActiveUserId(String userId) {
        redisTemplate.opsForSet().remove(ACTIVE_USERS_KEY, userId);
    }

    public Set<String> getActiveUserIds() {

        Set<String> users = redisTemplate.opsForSet()
                .members(ACTIVE_USERS_KEY);

        return users == null ? Collections.emptySet() : users;
    }
}