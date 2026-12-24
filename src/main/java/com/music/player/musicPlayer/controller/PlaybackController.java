package com.music.player.musicPlayer.controller;

import com.music.player.musicPlayer.dto.PlaybackRequest;
import com.music.player.musicPlayer.dto.PlaybackResponse;
import com.music.player.musicPlayer.enums.RepeatMode;
import com.music.player.musicPlayer.service.PlaybackService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/playback")
@SecurityRequirement(name = "bearerAuth")
public class PlaybackController {

    @Autowired
    PlaybackService playbackService;

    // Play first song in queue
    @PostMapping("/play")
    public ResponseEntity<PlaybackResponse> play() {
        return ResponseEntity.ok(playbackService.play());
    }

    // Play a specific queue item
    @PostMapping("/play/{queueItemId}")
    public ResponseEntity<PlaybackResponse> play(
            @PathVariable Long queueItemId) {
        return ResponseEntity.ok(playbackService.play(queueItemId));
    }

    // Pause
    @PostMapping("/pause")
    public ResponseEntity<PlaybackResponse> pause() {
        return ResponseEntity.ok(playbackService.pause());
    }

    // Resume
    @PostMapping("/resume")
    public ResponseEntity<PlaybackResponse> resume() {
        return ResponseEntity.ok(playbackService.resume());
    }

    // Stop
    @PostMapping("/stop")
    public ResponseEntity<PlaybackResponse> stop() {
        return ResponseEntity.ok(playbackService.stop());
    }

    // Next
    @PostMapping("/next")
    public ResponseEntity<PlaybackResponse> next() {
        return ResponseEntity.ok(playbackService.next());
    }

    // Previous
    @PostMapping("/previous")
    public ResponseEntity<PlaybackResponse> previous() {
        return ResponseEntity.ok(playbackService.previous());
    }

    // Seek
    @PutMapping("/seek")
    public ResponseEntity<PlaybackResponse> seek(
            @RequestParam Long positionMs) {
        return ResponseEntity.ok(playbackService.seek(positionMs));
    }

    // Shuffle
    @PutMapping("/shuffle")
    public ResponseEntity<PlaybackResponse> setShuffle(
            @RequestParam boolean enabled) {
        return ResponseEntity.ok(
                playbackService.setShuffle(enabled));
    }

    // Repeat
    @PutMapping("/repeat")
    public ResponseEntity<PlaybackResponse> setRepeatMode(
            @RequestParam RepeatMode mode) {
        return ResponseEntity.ok(
                playbackService.setRepeatMode(mode));
    }

    // Get playback state
    @GetMapping
    public ResponseEntity<PlaybackResponse> getPlaybackState() {
        return ResponseEntity.ok(
                playbackService.getPlaybackState());
    }

    @PutMapping("/state")
    public ResponseEntity<PlaybackResponse> updatePlaybackState(
            @RequestBody PlaybackRequest request) {

        return ResponseEntity.ok(
                playbackService.updatePlaybackState(request)
        );
    }
}