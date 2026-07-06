package com.opensourceradar.backend.dto.recommendation;

import com.opensourceradar.backend.dto.repository.RepositoryResponse;

public record RepositoryRecommendationResponse(
    RepositoryResponse repository, ScoreBreakdown score) {}
