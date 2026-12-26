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

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private CurrentUserService currentUserService;

    private String getPlaybackKey() {
        Long userId = currentUserService.getCurrentUser().getId();
        return "music-player:user:" + userId + ":playback";
    }

    public void savePlaybackState(PlaybackStateRedis state) {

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

        redisTemplate.opsForHash().putAll(getPlaybackKey(), data);
    }

    public PlaybackStateRedis getPlaybackState() {

        Map<Object, Object> data =
                redisTemplate.opsForHash().entries(getPlaybackKey());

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
        redisTemplate.delete(getPlaybackKey());
    }

    public Set<String> getActiveUserIds() {

        Set<String> users = redisTemplate.opsForSet()
                .members("music-player:active-users");

        return users == null ? Collections.emptySet() : users;
    }
}