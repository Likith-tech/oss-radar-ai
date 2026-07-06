package com.opensourceradar.backend.dto.recommendation;

import com.opensourceradar.backend.dto.bounty.BountyResponse;

public record BountyRecommendationResponse(BountyResponse bounty, ScoreBreakdown score) {}
