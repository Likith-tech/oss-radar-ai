package com.opensourceradar.backend.dto.opportunityscore;

import java.time.Instant;
import java.util.UUID;

public record OpportunityScoreResponse(
    UUID id,
    Double overallScore,
    Double difficultyScore,
    Double relevanceScore,
    Double freshnessScore,
    String modelVersion,
    Instant computedAt) {}
