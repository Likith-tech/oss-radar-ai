package com.opensourceradar.backend.controller;

import com.opensourceradar.backend.common.ApiResponse;
import com.opensourceradar.backend.common.AppConstants;
import com.opensourceradar.backend.dto.repositorymetrics.MetricsSummaryResponse;
import com.opensourceradar.backend.dto.repositorymetrics.RepositoryMetricsResponse;
import com.opensourceradar.backend.service.RepositoryMetricsService;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(AppConstants.API_BASE_PATH + "/metrics")
@RequiredArgsConstructor
public class MetricsController {

  private final RepositoryMetricsService repositoryMetricsService;

  @GetMapping
  public ApiResponse<MetricsSummaryResponse> getSummary() {
    return ApiResponse.ok(repositoryMetricsService.getSummary());
  }

  @GetMapping("/repositories/{repositoryId}")
  public ApiResponse<RepositoryMetricsResponse> getForRepository(@PathVariable UUID repositoryId) {
    return ApiResponse.ok(repositoryMetricsService.getMetricsForRepository(repositoryId));
  }
}
