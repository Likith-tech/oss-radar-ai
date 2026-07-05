package com.opensourceradar.backend.dto.source;

import com.opensourceradar.backend.enums.RepositorySource;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SourceCreateRequest(
    @NotBlank String name,
    @NotNull RepositorySource type,
    String baseUrl,
    String apiBaseUrl,
    boolean active) {}
