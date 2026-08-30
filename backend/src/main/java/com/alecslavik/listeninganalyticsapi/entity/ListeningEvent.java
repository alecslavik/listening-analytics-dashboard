package com.alecslavik.listeninganalyticsapi.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "listening_events")
public class ListeningEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "track_id", nullable = false)
    private Track track;

    @Column(name = "played_at", nullable = false)
    private Instant playedAt;

    protected ListeningEvent() {
    }

    public ListeningEvent(Track track, Instant playedAt) {
        this.track = track;
        this.playedAt = playedAt;
    }

    public Long getId() {
        return id;
    }

    public Track getTrack() {
        return track;
    }

    public Instant getPlayedAt() {
        return playedAt;
    }
}