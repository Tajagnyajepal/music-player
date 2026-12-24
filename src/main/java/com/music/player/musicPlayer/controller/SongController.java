package com.music.player.musicPlayer.controller;

import com.music.player.musicPlayer.dto.SongRequest;
import com.music.player.musicPlayer.dto.SongResponse;
import com.music.player.musicPlayer.service.SongService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/songs")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class SongController {

    private final SongService songService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SongResponse addSong(@RequestBody SongRequest request) {
        return songService.addSong(request);
    }

    //fetch all songs
    @GetMapping
    public List<SongResponse> allSong() {
        return songService.allSong();
    }
    //fetch all songs in an album
    @GetMapping("/artist/{artist}")
    public List<SongResponse> allSongByArtist(@PathVariable String artist) {
        return songService.allSongByArtist(artist);
    }
    //fetch all songs by an artist
    @GetMapping("/album/{album}")
    public List<SongResponse> allSongByAlbum(@PathVariable String album) {
        return songService.allSongByAlbum(album);
    }
    //search song
    @GetMapping("/search/{name}")
    public SongResponse fetchSongByName (@PathVariable String name) {
        return songService.fetchSongByName(name);
    }

    // Fetch all songs in a playlist
    @GetMapping("/playlist/{name}")
    public ResponseEntity<List<SongResponse>> fetchAllSongsInPlaylist(
            @PathVariable String name) {

        return ResponseEntity.ok(
                songService.fetchAllSongsInPlaylist(name)
        );
    }

}
