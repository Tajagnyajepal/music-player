package com.music.player.musicPlayer.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class QueueItemResponse {

    private Long id;
    private Integer position;
    private String songName;
    private String artistName;
    private String albumName;
}
