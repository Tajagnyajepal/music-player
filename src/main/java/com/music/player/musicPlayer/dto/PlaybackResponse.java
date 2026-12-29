package com.music.player.musicPlayer.dto;

import com.music.player.musicPlayer.enums.PlaybackStatus;
import com.music.player.musicPlayer.enums.RepeatMode;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PlaybackResponse {

    private String songName;
    private String artistName;
    private String albumName;
    private Long duration;
    private Long positionMs;
    private PlaybackStatus status;
    private RepeatMode repeatMode;
    private boolean shuffle;
    private Integer currentQueueIndex;
    private String youtubeVideoId;
}
