package com.music.player.musicPlayer.repository;

import com.music.player.musicPlayer.entity.QueueItem;
import com.music.player.musicPlayer.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QueueItemRepository extends JpaRepository<QueueItem, Long> {
    List<QueueItem> findAllByUserOrderByPositionAsc(User user);
    List<QueueItem> findAllByUser(User user);
    java.util.Optional<QueueItem> findByIdAndUser(Long id, User user);
    void deleteAllByUser(User user);
}
