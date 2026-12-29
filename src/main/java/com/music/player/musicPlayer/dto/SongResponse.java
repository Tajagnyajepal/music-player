package com.music.player.musicPlayer.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SongResponse {

    private Long id;
    private String name;
    private Long artistId;
    private String artistName;
    private Long albumId;
    private String albumTitle;
    private String youtubeVideoId;
    private Long duration;
}
