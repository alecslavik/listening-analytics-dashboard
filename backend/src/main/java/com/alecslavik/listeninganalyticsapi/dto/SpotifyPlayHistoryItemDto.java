package com.alecslavik.listeninganalyticsapi.dto;

public class SpotifyPlayHistoryItemDto {
    private SpotifyTrackDto track;

    @com.fasterxml.jackson.annotation.JsonProperty("played_at")
    private String playedAt;

    public SpotifyTrackDto getTrack() { return track; }
    public void setTrack(SpotifyTrackDto track) { this.track = track; }
    public String getPlayedAt() { return playedAt; }
    public void setPlayedAt(String playedAt) { this.playedAt = playedAt; }
}