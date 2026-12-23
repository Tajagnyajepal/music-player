package com.music.player.musicPlayer.repository;

import com.music.player.musicPlayer.entity.Playlist;
import com.music.player.musicPlayer.entity.PlaylistSong;
import com.music.player.musicPlayer.entity.Song;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlaylistSongRepository extends JpaRepository<PlaylistSong, Long> {
    List<PlaylistSong> findByPlaylist (Playlist playlist);

    PlaylistSong findByPlaylistAndSong(Playlist playlist, Song song);

    List<PlaylistSong> findByPlaylistOrderByPositionAsc(Playlist playlist);
}
