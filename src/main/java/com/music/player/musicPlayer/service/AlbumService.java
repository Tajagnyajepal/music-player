package com.music.player.musicPlayer.service;

import com.music.player.musicPlayer.dto.AlbumRequest;
import com.music.player.musicPlayer.dto.AlbumResponse;
import com.music.player.musicPlayer.dto.ArtistRequest;
import com.music.player.musicPlayer.entity.Album;
import com.music.player.musicPlayer.entity.Artist;
import com.music.player.musicPlayer.entity.Song;
import com.music.player.musicPlayer.repository.AlbumRepository;
import com.music.player.musicPlayer.repository.ArtistRepository;
import com.music.player.musicPlayer.repository.SongRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AlbumService {

    @Autowired
    AlbumRepository albumRepository;
    @Autowired
    ArtistRepository artistRepository;
    @Autowired
    ArtistService artistService;
    @Autowired
    SongRepository songRepository;

    public AlbumResponse createAlbum(AlbumRequest albumRequest) {
        Album album = new Album();
        album.setName(albumRequest.getName());
        Artist artist = artistRepository.findByName(albumRequest.getArtistName());
        if (artist != null) {
            album.setArtist(artist);
        } else {
            ArtistRequest artistRequest = new ArtistRequest(albumRequest.getArtistName());
            artistService.addArtist(artistRequest);
        }

        return mapToResponse(albumRepository.save(album));
    }

    private AlbumResponse mapToResponse(Album album) {
        return AlbumResponse.builder()
                .id(album.getId())
                .name(album.getName())
                .songs(songRepository.findByAlbum(album)
                        .stream()
                        .map(Song::getName)
                        .toList())
                .artistName(album.getArtist().getName())
                .build();
    }
}
