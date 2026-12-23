package com.music.player.musicPlayer.entity;

import com.music.player.musicPlayer.enums.PlaybackStatus;
import com.music.player.musicPlayer.enums.RepeatMode;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "PlaybackState")
public class PlaybackState {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "current_song_id")
    private Song currentSong;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PlaybackStatus status;

    @Column(nullable = false)
    private Long positionMs;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RepeatMode repeatMode;

    @Column(nullable = false)
    private boolean shuffle;

    private Integer currentQueueIndex;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;
}
