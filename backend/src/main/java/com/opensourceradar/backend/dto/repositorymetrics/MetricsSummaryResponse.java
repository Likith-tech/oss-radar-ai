package com.opensourceradar.backend.dto.repositorymetrics;

import java.time.Instant;

public record MetricsSummaryResponse(
    int totalRepositoriesAnalyzed, double averageHealthScore, Instant generatedAt) {}
