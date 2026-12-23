package com.music.player.musicPlayer.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ArtistResponse {

    private Long id;
    private String name;
}
