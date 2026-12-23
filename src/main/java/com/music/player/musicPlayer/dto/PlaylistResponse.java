package com.music.player.musicPlayer.dto;

import com.music.player.musicPlayer.entity.Song;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class PlaylistResponse {
    private Long id;
    private String name;
    private List<Song> songs;
}
