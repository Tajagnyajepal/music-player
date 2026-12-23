package com.music.player.musicPlayer.repository;

import com.music.player.musicPlayer.entity.Album;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AlbumRepository extends JpaRepository<Album, Long> {

    Album findByName(String name);
}
