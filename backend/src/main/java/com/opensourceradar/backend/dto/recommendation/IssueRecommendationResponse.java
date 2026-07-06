package com.opensourceradar.backend.dto.recommendation;

import com.opensourceradar.backend.dto.issue.IssueResponse;

public record IssueRecommendationResponse(IssueResponse issue, ScoreBreakdown score) {}
