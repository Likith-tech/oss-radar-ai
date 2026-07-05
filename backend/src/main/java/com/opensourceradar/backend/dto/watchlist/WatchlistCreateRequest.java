package com.opensourceradar.backend.dto.watchlist;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record WatchlistCreateRequest(@NotNull UUID repositoryId) {}
