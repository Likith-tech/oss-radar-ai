package com.opensourceradar.backend.dto.opportunity;

import com.opensourceradar.backend.dto.opportunityscore.OpportunityScoreResponse;
import com.opensourceradar.backend.dto.source.SourceResponse;
import com.opensourceradar.backend.enums.Difficulty;
import com.opensourceradar.backend.enums.OpportunityType;
import java.time.Instant;
import java.util.UUID;

public record OpportunityResponse(
    UUID id,
    OpportunityType type,
    String title,
    String description,
    String url,
    Difficulty difficulty,
    Instant publishedAt,
    Instant expiresAt,
    SourceResponse source,
    OpportunityScoreResponse score) {}
