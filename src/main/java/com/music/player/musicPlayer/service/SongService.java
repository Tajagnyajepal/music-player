package com.music.player.musicPlayer.service;

import com.music.player.musicPlayer.dto.SongRequest;
import com.music.player.musicPlayer.dto.SongResponse;
import com.music.player.musicPlayer.entity.Album;
import com.music.player.musicPlayer.entity.Artist;
import com.music.player.musicPlayer.entity.Playlist;
import com.music.player.musicPlayer.entity.Song;
import com.music.player.musicPlayer.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SongService {

    @Autowired
    SongRepository songRepository;
    @Autowired
    ArtistRepository artistRepository;
    @Autowired
    AlbumRepository albumRepository;
    @Autowired
    PlaylistSongRepository playlistSongRepository;
    @Autowired
    PlaylistRepository playlistRepository;
    @Autowired
    CurrentUserService currentUserService;

    public SongResponse addSong(SongRequest song){
        Song newSong = new Song();
        newSong.setName(song.getName());
        newSong.setYoutubeVideoId(song.getYoutubeVideoId());
        newSong.setDuration(song.getDuration());
        // check if artist exist
        Artist artist = artistRepository.findByName(song.getArtistName());
        if (artist == null) {
            artist = new Artist();
            artist.setName(song.getArtistName());
            artist = artistRepository.save(artist);
        }

        newSong.setArtist(artist);
        // check if album exist
        Album album = albumRepository.findByName(song.getAlbumName());
        if (album == null) {
            album = new Album();
            album.setName(song.getAlbumName());
            album.setArtist(artist);
            album = albumRepository.save(album);
        }

        newSong.setAlbum(album);
        return mapToResponse(songRepository.save(newSong));

    }

    private SongResponse mapToResponse(Song song) {
        return SongResponse.builder()
                .id(song.getId())
                .name(song.getName())
                .artistId(song.getArtist() != null ? song.getArtist().getId() : null)
                .artistName(song.getArtist() != null ? song.getArtist().getName() : null)
                .albumId(song.getAlbum() != null ? song.getAlbum().getId() : null)
                .albumTitle(song.getAlbum() != null ? song.getAlbum().getName() : null)
                .youtubeVideoId(song.getYoutubeVideoId())
                .duration(song.getDuration())
                .build();
    }

    public List<SongResponse> allSong() {
        return songRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<SongResponse> allSongByArtist(String artist) {
        Artist artist1 = artistRepository.findByName(artist);
        return songRepository.findByArtist(artist1)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<SongResponse> allSongByAlbum(String album) {
        Album artist1 = albumRepository.findByName(album);
        return songRepository.findByAlbum(artist1)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public SongResponse fetchSongByName(String name) {
        Song song = songRepository.findByName(name);
        return song == null ? null : mapToResponse(song);
    }

    // fetch all song in a playlist
    public List<SongResponse> fetchAllSongsInPlaylist(String name) {

        Playlist playlist = playlistRepository.findByNameAndUser(
                name, currentUserService.getCurrentUser());

        if (playlist == null) {
            throw new RuntimeException("Playlist not found");
        }

        return playlistSongRepository.findByPlaylist(playlist)
                .stream()
                .map(playlistSong -> mapToResponse(playlistSong.getSong()))
                .toList();
    }
}
