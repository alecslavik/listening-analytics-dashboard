package com.alecslavik.listeninganalyticsapi.controller;

import com.alecslavik.listeninganalyticsapi.service.SpotifySyncService;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.annotation.RegisteredOAuth2AuthorizedClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SyncController {

    private final SpotifySyncService spotifySyncService;

    public SyncController(SpotifySyncService spotifySyncService) {
        this.spotifySyncService = spotifySyncService;
    }

    @GetMapping("/sync")
    public String sync(@RegisteredOAuth2AuthorizedClient("spotify") OAuth2AuthorizedClient authorizedClient) {
        int count = spotifySyncService.syncRecentlyPlayed(authorizedClient);
        return "Synced " + count + " new listening events.";
    }
}