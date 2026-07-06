package com.opensourceradar.backend.service;

import com.opensourceradar.backend.dto.repositorymetrics.MetricsSummaryResponse;
import com.opensourceradar.backend.dto.repositorymetrics.RepositoryMetricsResponse;
import java.util.UUID;

public interface RepositoryMetricsService {

  RepositoryMetricsResponse getMetricsForRepository(UUID repositoryId);

  MetricsSummaryResponse getSummary();
}
