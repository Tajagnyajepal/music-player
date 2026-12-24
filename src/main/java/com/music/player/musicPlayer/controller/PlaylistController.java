package com.music.player.musicPlayer.controller;

import com.music.player.musicPlayer.dto.PlaylistRequest;
import com.music.player.musicPlayer.dto.PlaylistResponse;
import com.music.player.musicPlayer.service.PlaylistService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/playlist")
@SecurityRequirement(name = "bearerAuth")
public class PlaylistController {

    @Autowired
    PlaylistService playlistService;

    // Create playlist
    @PostMapping
    public ResponseEntity<PlaylistResponse> createPlaylist(
            @RequestBody PlaylistRequest name) {

        return new ResponseEntity<>(
                playlistService.createPlaylist(name.getName()),
                HttpStatus.CREATED
        );
    }

    // Add song to playlist
    @PostMapping("/{playlistName}/songs")
    public ResponseEntity<Void> addSongToPlaylist(
            @PathVariable String playlistName,
            @RequestParam String songName) {

        playlistService.addSongToPlaylist(playlistName, songName);

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    // Remove song from playlist
    @DeleteMapping("/{playlistName}/songs")
    public ResponseEntity<Void> removeSongFromPlaylist(
            @PathVariable String playlistName,
            @RequestParam String songName) {

        playlistService.removeSongFromPlaylist(playlistName, songName);

        return ResponseEntity.noContent().build();
    }

    // Delete playlist
    @DeleteMapping("/{name}")
    public ResponseEntity<Void> deletePlaylist(
            @PathVariable String name) {

        playlistService.deletePlaylist(name);

        return ResponseEntity.noContent().build();
    }

    // Fetch all playlists
    @GetMapping
    public ResponseEntity<List<PlaylistResponse>> fetchAllPlaylist() {

        return ResponseEntity.ok(playlistService.fetchAllPlaylist());
    }

}
