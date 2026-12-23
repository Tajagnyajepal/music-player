package com.music.player.musicPlayer.dto;

import lombok.Data;
import lombok.NonNull;

@Data
public class ArtistRequest {

    @NonNull
    private String name;
}
