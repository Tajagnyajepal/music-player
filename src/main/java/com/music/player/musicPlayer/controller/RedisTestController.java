package com.music.player.musicPlayer.controller;

import com.music.player.musicPlayer.model.PlaybackStateRedis;
import com.music.player.musicPlayer.service.PlaybackRedisService;
import com.music.player.musicPlayer.service.RedisService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/redis")
@SecurityRequirement(name = "bearerAuth")
public class RedisTestController {

    @Autowired
    RedisService redisService;
    @Autowired
    PlaybackRedisService playbackRedisService;

    @GetMapping("/test")
    public String testRedis() {

        redisService.save("music-player:test", "Redis Connected!");

        return redisService.get("music-player:test");
    }

    @PostMapping("/playback")
    public String savePlayback() {

        PlaybackStateRedis state = new PlaybackStateRedis();

        state.setCurrentSongId(1L);
        state.setStatus("PLAYING");
        state.setPositionMs(0L);
        state.setRepeatMode("OFF");
        state.setShuffle(false);
        state.setCurrentQueueIndex(0);
        state.setDuration(0L);

        playbackRedisService.savePlaybackState(state);

        return "Playback state saved in Redis";
    }

}
