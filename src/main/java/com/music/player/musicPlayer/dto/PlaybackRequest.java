package com.music.player.musicPlayer.dto;

import com.music.player.musicPlayer.enums.PlaybackStatus;
import lombok.Data;

@Data
public class PlaybackRequest {

    private PlaybackStatus status;
}