package com.opensourceradar.backend.service;

import com.opensourceradar.backend.dto.watchlist.WatchlistCreateRequest;
import com.opensourceradar.backend.dto.watchlist.WatchlistResponse;
import java.util.List;
import java.util.UUID;

public interface WatchlistService {

  WatchlistResponse addToWatchlist(UUID userId, WatchlistCreateRequest request);

  List<WatchlistResponse> getWatchlistForUser(UUID userId);

  void removeFromWatchlist(UUID userId, UUID repositoryId);
}
