package com.music.player.musicPlayer.model;

import lombok.Data;

@Data
public class PlaybackStateRedis {

    private Long currentSongId;

    private String status;

    private Long positionMs;

    private String repeatMode;

    private boolean shuffle;

    private Integer currentQueueIndex;

    private Long duration;

}
