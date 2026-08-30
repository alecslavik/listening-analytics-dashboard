package com.alecslavik.listeninganalyticsapi.dto;

import java.util.List;

public class SpotifyRecentlyPlayedResponseDto {
    private List<SpotifyPlayHistoryItemDto> items;

    public List<SpotifyPlayHistoryItemDto> getItems() { return items; }
    public void setItems(List<SpotifyPlayHistoryItemDto> items) { this.items = items; }
}