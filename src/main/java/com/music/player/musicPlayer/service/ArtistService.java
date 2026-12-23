package com.music.player.musicPlayer.service;

import com.music.player.musicPlayer.dto.ArtistRequest;
import com.music.player.musicPlayer.dto.ArtistResponse;
import com.music.player.musicPlayer.entity.Artist;
import com.music.player.musicPlayer.repository.ArtistRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ArtistService {

    @Autowired
    ArtistRepository artistRepository;

    public ArtistResponse addArtist(ArtistRequest artistRequest) {
        Artist artist = new Artist();
        artist.setName(artistRequest.getName());
        return mapToResponse(artistRepository.save(artist));
    }

    public ArtistResponse mapToResponse(Artist artist) {
        return ArtistResponse.builder()
                .id(artist.getId())
                .name(artist.getName())
                .build();
    }
}
