package com.music.player.musicPlayer.repository;

import com.music.player.musicPlayer.entity.Album;
import com.music.player.musicPlayer.entity.Artist;
import com.music.player.musicPlayer.entity.Song;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SongRepository extends JpaRepository<Song, Long> {

    List<Song> findByAlbum (Album album);
    List<Song> findByArtist (Artist artist);

    Song findByName(String name);
}
