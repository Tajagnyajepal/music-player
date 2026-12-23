package com.music.player.musicPlayer.repository;

import com.music.player.musicPlayer.entity.Playlist;
import com.music.player.musicPlayer.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlaylistRepository extends JpaRepository<Playlist, Long> {
    Playlist findByNameAndUser(String name, User user);
    List<Playlist> findAllByUser(User user);
}
