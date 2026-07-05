package com.opensourceradar.backend.dto.repository;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record RepositoryCreateRequest(
    @NotBlank String name,
    @NotBlank String fullName,
    UUID organizationId,
    @NotNull UUID sourceId,
    UUID primaryLanguageId,
    String url,
    String description,
    Long githubRepoId) {}
