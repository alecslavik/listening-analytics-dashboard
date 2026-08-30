package com.alecslavik.listeninganalyticsapi.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "tracks")
public class Track {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "spotify_id", nullable = false, unique = true)
    private String spotifyId;

    @Column(nullable = false)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "artist_id", nullable = false)
    private Artist artist;

    private String album;

    @Column(name = "duration_ms")
    private Integer durationMs;

    protected Track() {
    }

    public Track(String spotifyId, String name, Artist artist, String album, Integer durationMs) {
        this.spotifyId = spotifyId;
        this.name = name;
        this.artist = artist;
        this.album = album;
        this.durationMs = durationMs;
    }

    public Long getId() {
        return id;
    }

    public String getSpotifyId() {
        return spotifyId;
    }

    public String getName() {
        return name;
    }

    public Artist getArtist() {
        return artist;
    }

    public String getAlbum() {
        return album;
    }

    public Integer getDurationMs() {
        return durationMs;
    }
}