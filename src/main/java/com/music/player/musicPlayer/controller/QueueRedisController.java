package com.music.player.musicPlayer.controller;

import com.music.player.musicPlayer.service.QueueRedisService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/redis/queue")
@SecurityRequirement(name = "bearerAuth")
public class QueueRedisController {

    @Autowired
    QueueRedisService queueRedisService;

    @PostMapping("/{songId}")
    public String addSong(@PathVariable Long songId) {
        queueRedisService.addSong(songId);
        return "Song added to queue";
    }

    @GetMapping
    public List<String> getQueue() {
        return queueRedisService.getQueue();
    }

    @DeleteMapping("/{songId}")
    public String removeSong(@PathVariable Long songId) {
        queueRedisService.removeSong(songId);
        return "Song removed from queue";
    }

    @DeleteMapping
    public String clearQueue() {
        queueRedisService.clearQueue();
        return "Queue cleared";
    }

    @GetMapping("/size")
    public Long getQueueSize() {
        return queueRedisService.getQueueSize();
    }

    @PostMapping("/playlist/{playlistName}")
    public ResponseEntity<Void> playPlaylist(
            @PathVariable String playlistName) {

        queueRedisService.playPlaylist(playlistName);

        return ResponseEntity.ok().build();
    }
}
