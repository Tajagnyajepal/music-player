package com.music.player.musicPlayer.repository;

import com.music.player.musicPlayer.entity.PlaybackState;
import com.music.player.musicPlayer.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PlaybackStateRepository extends JpaRepository<PlaybackState, Long> {
    java.util.Optional<PlaybackState> findByUser(User user);
}
