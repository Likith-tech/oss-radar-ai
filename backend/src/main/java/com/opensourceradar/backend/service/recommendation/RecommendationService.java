package com.opensourceradar.backend.service.recommendation;

import com.opensourceradar.backend.dto.recommendation.BountyRecommendationResponse;
import com.opensourceradar.backend.dto.recommendation.IssueRecommendationResponse;
import com.opensourceradar.backend.dto.recommendation.RecommendationFilter;
import com.opensourceradar.backend.dto.recommendation.RepositoryRecommendationResponse;
import java.util.List;
import java.util.UUID;

public interface RecommendationService {

  List<IssueRecommendationResponse> recommendIssues(
      UUID userId, RecommendationFilter filter, int limit);

  List<RepositoryRecommendationResponse> recommendRepositories(
      UUID userId, RecommendationFilter filter, int limit);

  List<BountyRecommendationResponse> recommendBounties(
      UUID userId, RecommendationFilter filter, int limit);
}
