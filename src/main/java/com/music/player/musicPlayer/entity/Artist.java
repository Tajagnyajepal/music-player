package com.music.player.musicPlayer.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "Artist")
public class Artist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;
}
