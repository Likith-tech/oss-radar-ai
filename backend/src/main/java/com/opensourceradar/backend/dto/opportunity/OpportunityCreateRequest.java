package com.opensourceradar.backend.dto.opportunity;

import com.opensourceradar.backend.enums.Difficulty;
import com.opensourceradar.backend.enums.OpportunityType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.UUID;

public record OpportunityCreateRequest(
    @NotNull OpportunityType type,
    @NotNull UUID sourceId,
    UUID repositoryId,
    UUID issueId,
    UUID bountyId,
    UUID jobOpportunityId,
    @NotBlank String title,
    String description,
    String url,
    Difficulty difficulty,
    Instant publishedAt,
    Instant expiresAt) {}
