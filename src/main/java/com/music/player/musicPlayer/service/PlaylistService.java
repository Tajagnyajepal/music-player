package com.music.player.musicPlayer.service;

import com.music.player.musicPlayer.dto.PlaylistResponse;
import com.music.player.musicPlayer.entity.Playlist;
import com.music.player.musicPlayer.entity.PlaylistSong;
import com.music.player.musicPlayer.entity.Song;
import com.music.player.musicPlayer.entity.User;
import com.music.player.musicPlayer.repository.PlaylistRepository;
import com.music.player.musicPlayer.repository.PlaylistSongRepository;
import com.music.player.musicPlayer.repository.SongRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PlaylistService {

    @Autowired
    PlaylistRepository playlistRepository;
    @Autowired
    PlaylistSongRepository playlistSongRepository;
    @Autowired
    SongRepository songRepository;
    @Autowired
    CurrentUserService currentUserService;

    // create playlist
    public PlaylistResponse createPlaylist(String name) {
        Playlist playlist = new Playlist();
        playlist.setName(name);
        playlist.setUser(currentUserService.getCurrentUser());
        return mapToResponse(playlistRepository.save(playlist));
    }

    private PlaylistResponse mapToResponse(Playlist save) {
        return PlaylistResponse.builder()
                .id(save.getId())
                .name(save.getName())
                .songs(playlistSongRepository.findByPlaylist(save)
                        .stream()
                        .map(PlaylistSong::getSong)
                        .toList())
                .build();
    }

    // add song to playlist
    public void addSongToPlaylist(String playlist, String song) {
        User user = currentUserService.getCurrentUser();
        Playlist playlist1 = playlistRepository.findByNameAndUser(playlist, user);
        if (playlist1 == null) {
            throw new RuntimeException("Playlist not found");
        }
        Song song1 = songRepository.findByName(song);
        if (song1 == null) {
            throw new RuntimeException("Song not found");
        }

        PlaylistSong playlistSong = new PlaylistSong();

        playlistSong.setPlaylist(playlist1);
        playlistSong.setSong(song1);
        playlistSong.setPosition(playlistSongRepository
                .findByPlaylistOrderByPositionAsc(playlist1).size()+1);

        playlistSongRepository.save(playlistSong);
    }

    // remove song from playlist
    @Transactional
    public void removeSongFromPlaylist(String playlistName, String songName) {

        User user = currentUserService.getCurrentUser();
        Playlist playlist = playlistRepository.findByNameAndUser(playlistName, user);

        if (playlist == null) {
            throw new RuntimeException("Playlist not found");
        }

        Song song = songRepository.findByName(songName);

        if (song == null) {
            throw new RuntimeException("Song not found");
        }

        PlaylistSong playlistSong = playlistSongRepository
                .findByPlaylistAndSong(playlist, song);

        if (playlistSong == null) {
            throw new RuntimeException("Song not found in playlist");
        }

        playlistSongRepository.delete(playlistSong);

        List<PlaylistSong> remainingSongs = playlistSongRepository
                .findByPlaylistOrderByPositionAsc(playlist);

        for (int i = 0; i < remainingSongs.size(); i++) {
            remainingSongs.get(i).setPosition(i + 1);
        }

        playlistSongRepository.saveAll(remainingSongs);
    }

    // delete playlist
    public void deletePlaylist(String name) {
        Playlist playlist = playlistRepository.findByNameAndUser(name, currentUserService.getCurrentUser());
        if(playlist!=null)
            playlistRepository.delete(playlist);
    }
    // fetch all playlist
    public List<PlaylistResponse> fetchAllPlaylist () {
        return playlistRepository.findAllByUser(currentUserService.getCurrentUser())
                .stream()
                .map(this :: mapToResponse)
                .toList();
    }
}
