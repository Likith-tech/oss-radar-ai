package com.opensourceradar.backend.dto.repository;

import java.util.UUID;

public record RepositoryUpdateRequest(
    String description, Integer stars, Integer forks, UUID primaryLanguageId) {}
