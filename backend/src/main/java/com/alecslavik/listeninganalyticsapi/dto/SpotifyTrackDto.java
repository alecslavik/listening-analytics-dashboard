package com.alecslavik.listeninganalyticsapi.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public class SpotifyTrackDto {
    private String id;
    private String name;

    @JsonProperty("duration_ms")
    private int durationMs;

    private SpotifyAlbumDto album;
    private List<SpotifyArtistDto> artists;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getDurationMs() { return durationMs; }
    public void setDurationMs(int durationMs) { this.durationMs = durationMs; }
    public SpotifyAlbumDto getAlbum() { return album; }
    public void setAlbum(SpotifyAlbumDto album) { this.album = album; }
    public List<SpotifyArtistDto> getArtists() { return artists; }
    public void setArtists(List<SpotifyArtistDto> artists) { this.artists = artists; }
}