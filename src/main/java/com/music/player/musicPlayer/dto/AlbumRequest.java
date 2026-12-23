package com.music.player.musicPlayer.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AlbumRequest {

    private String name;
    private String artistName;
}
