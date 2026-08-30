package com.alecslavik.listeninganalyticsapi.controller;

import com.alecslavik.listeninganalyticsapi.repository.ListeningEventRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
public class AnalyticsController {

    private final ListeningEventRepository listeningEventRepository;

    public AnalyticsController(ListeningEventRepository listeningEventRepository) {
        this.listeningEventRepository = listeningEventRepository;
    }

    @GetMapping("/analytics/top-artists")
    public List<Map<String, Object>> topArtists() {
        return listeningEventRepository.countPlaysByArtist().stream()
                .map(row -> Map.of("artist", row[0], "playCount", row[1]))
                .collect(Collectors.toList());
    }

    @GetMapping("/analytics/top-tracks")
    public List<Map<String, Object>> topTracks() {
        return listeningEventRepository.countPlaysByTrack().stream()
                .map(row -> Map.of("track", row[0], "artist", row[1], "playCount", row[2]))
                .collect(Collectors.toList());
    }

    @GetMapping("/analytics/total-listening-time")
    public Map<String, Object> totalListeningTime() {
        long ms = listeningEventRepository.totalListeningTimeMs();
        long minutes = ms / 1000 / 60;
        return Map.of("totalMs", ms, "totalMinutes", minutes);
    }
}