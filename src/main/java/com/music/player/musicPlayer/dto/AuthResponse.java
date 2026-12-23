package com.music.player.musicPlayer.dto;

public record AuthResponse(String token, String tokenType, long expiresIn) {
}
