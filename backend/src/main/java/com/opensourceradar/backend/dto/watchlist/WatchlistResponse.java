package com.opensourceradar.backend.dto.watchlist;

import com.opensourceradar.backend.dto.repository.RepositoryResponse;
import java.time.Instant;
import java.util.UUID;

public record WatchlistResponse(UUID id, RepositoryResponse repository, Instant createdAt) {}
