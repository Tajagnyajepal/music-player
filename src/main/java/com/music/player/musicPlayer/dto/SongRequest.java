package com.music.player.musicPlayer.dto;

import lombok.Data;
import lombok.NonNull;

@Data
public class SongRequest {

    @NonNull
    private String name;
    private String artistName;
    private String albumName;
    private String youtubeVideoId;
    private Long duration;
}
