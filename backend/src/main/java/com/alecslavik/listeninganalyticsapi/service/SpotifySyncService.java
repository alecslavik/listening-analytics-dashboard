package com.alecslavik.listeninganalyticsapi.service;

import com.alecslavik.listeninganalyticsapi.dto.*;
import com.alecslavik.listeninganalyticsapi.entity.*;
import com.alecslavik.listeninganalyticsapi.repository.*;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.Instant;

@Service
public class SpotifySyncService {

    private final ArtistRepository artistRepository;
    private final TrackRepository trackRepository;
    private final ListeningEventRepository listeningEventRepository;
    private final RestClient restClient = RestClient.create();

    public SpotifySyncService(ArtistRepository artistRepository,
                               TrackRepository trackRepository,
                               ListeningEventRepository listeningEventRepository) {
        this.artistRepository = artistRepository;
        this.trackRepository = trackRepository;
        this.listeningEventRepository = listeningEventRepository;
    }

    public int syncRecentlyPlayed(OAuth2AuthorizedClient authorizedClient) {
        String accessToken = authorizedClient.getAccessToken().getTokenValue();

        SpotifyRecentlyPlayedResponseDto response = restClient.get()
                .uri("https://api.spotify.com/v1/me/player/recently-played?limit=50")
                .header("Authorization", "Bearer " + accessToken)
                .retrieve()
                .body(SpotifyRecentlyPlayedResponseDto.class);

        if (response == null || response.getItems() == null) {
            return 0;
        }

        int savedCount = 0;

        for (SpotifyPlayHistoryItemDto item : response.getItems()) {
            SpotifyTrackDto trackDto = item.getTrack();

            // Skip if we've already saved this exact track+timestamp combo
            Instant playedAt = Instant.parse(item.getPlayedAt());

            Track track = findOrCreateTrack(trackDto, accessToken);

            boolean alreadyExists = listeningEventRepository.findAll().stream()
                    .anyMatch(le -> le.getTrack().getId().equals(track.getId())
                            && le.getPlayedAt().equals(playedAt));

            if (!alreadyExists) {
                ListeningEvent event = new ListeningEvent(track, playedAt);
                listeningEventRepository.save(event);
                savedCount++;
            }
        }

        return savedCount;
    }

    private Track findOrCreateTrack(SpotifyTrackDto trackDto, String accessToken) {
        return trackRepository.findBySpotifyId(trackDto.getId())
                .orElseGet(() -> {
                    Artist artist = findOrCreateArtist(trackDto.getArtists().get(0), accessToken);
                    Track newTrack = new Track(
                            trackDto.getId(),
                            trackDto.getName(),
                            artist,
                            trackDto.getAlbum() != null ? trackDto.getAlbum().getName() : null,
                            trackDto.getDurationMs()
                    );
                    return trackRepository.save(newTrack);
                });
    }

    private Artist findOrCreateArtist(SpotifyArtistDto artistDto, String accessToken) {
        return artistRepository.findBySpotifyId(artistDto.getId())
                .orElseGet(() -> {
                    Artist newArtist = new Artist(artistDto.getId(), artistDto.getName());

                    SpotifyArtistDetailDto detail = restClient.get()
                            .uri("https://api.spotify.com/v1/artists/" + artistDto.getId())
                            .header("Authorization", "Bearer " + accessToken)
                            .retrieve()
                            .body(SpotifyArtistDetailDto.class);

                    if (detail != null && detail.getGenres() != null) {
                        newArtist.setGenres(detail.getGenres());
                    }

                    return artistRepository.save(newArtist);
                });
    }
}