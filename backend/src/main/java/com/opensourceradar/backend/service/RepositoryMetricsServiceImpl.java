package com.opensourceradar.backend.service;

import com.opensourceradar.backend.dto.repositorymetrics.MetricsSummaryResponse;
import com.opensourceradar.backend.dto.repositorymetrics.RepositoryMetricsResponse;
import com.opensourceradar.backend.entity.RepositoryMetrics;
import com.opensourceradar.backend.exception.ResourceNotFoundException;
import com.opensourceradar.backend.mapper.RepositoryMetricsMapper;
import com.opensourceradar.backend.repository.RepositoryMetricsRepository;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RepositoryMetricsServiceImpl implements RepositoryMetricsService {

  private final RepositoryMetricsRepository repositoryMetricsRepository;
  private final RepositoryMetricsMapper repositoryMetricsMapper;

  @Override
  public RepositoryMetricsResponse getMetricsForRepository(UUID repositoryId) {
    return repositoryMetricsMapper.toResponse(
        repositoryMetricsRepository
            .findByRepositoryId(repositoryId)
            .orElseThrow(
                () ->
                    new ResourceNotFoundException(
                        "No metrics computed yet for repository: " + repositoryId)));
  }

  @Override
  public MetricsSummaryResponse getSummary() {
    List<RepositoryMetrics> all = repositoryMetricsRepository.findAll();
    double averageHealth =
        all.stream().mapToDouble(RepositoryMetrics::getHealthScore).average().orElse(0.0);
    return new MetricsSummaryResponse(all.size(), averageHealth, Instant.now());
  }
}
