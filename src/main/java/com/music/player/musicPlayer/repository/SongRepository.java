package com.music.player.musicPlayer.repository;

import com.music.player.musicPlayer.entity.Album;
import com.music.player.musicPlayer.entity.Artist;
import com.music.player.musicPlayer.entity.Song;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SongRepository extends JpaRepository<Song, Long> {

    List<Song> findByAlbum (Album album);
    List<Song> findByArtist (Artist artist);

    Song findByName(String name);

    @EntityGraph(attributePaths = {"artist", "album"})
    @Query("select s from Song s where s.id = :id")
    Optional<Song> findWithArtistAndAlbumById(@Param("id") Long id);
}
