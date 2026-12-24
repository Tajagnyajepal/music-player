package com.music.player.musicPlayer.controller;

import com.music.player.musicPlayer.dto.QueueItemResponse;
import com.music.player.musicPlayer.service.QueueService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/queue")
@SecurityRequirement(name = "bearerAuth")
public class QueueController {

    @Autowired
    QueueService queueService;

    // Add song to queue
    @PostMapping
    public ResponseEntity<QueueItemResponse> addSongToQueue(
            @RequestParam String songName) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(queueService.addSongToQueue(songName));
    }

    // Fetch queue
    @GetMapping
    public ResponseEntity<List<QueueItemResponse>> fetchQueue() {

        return ResponseEntity.ok(queueService.fetchQueue());
    }

    // Remove song from queue
    @DeleteMapping("/{queueItemId}")
    public ResponseEntity<Void> removeSongFromQueue(
            @PathVariable Long queueItemId) {

        queueService.removeSongFromQueue(queueItemId);

        return ResponseEntity.noContent().build();
    }

    // Clear queue
    @DeleteMapping
    public ResponseEntity<Void> clearQueue() {

        queueService.clearQueue();

        return ResponseEntity.noContent().build();
    }

    // Load playlist songs into queue
    @PostMapping("/playlist/{playlistName}")
    public ResponseEntity<Void> playPlaylist(
            @PathVariable String playlistName) {

        queueService.playPlaylist(playlistName);

        return ResponseEntity.ok().build();
    }

    // Move song to another position
    @PutMapping("/{queueItemId}/position")
    public ResponseEntity<Void> moveSongInQueue(
            @PathVariable Long queueItemId,
            @RequestParam Integer newPosition) {

        queueService.moveSongInQueue(queueItemId, newPosition);

        return ResponseEntity.ok().build();
    }
}