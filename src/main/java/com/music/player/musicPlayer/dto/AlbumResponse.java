package com.music.player.musicPlayer.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class AlbumResponse {

    private Long id;
    private String name;
    private String artistName;
    private List<String> songs;
}
