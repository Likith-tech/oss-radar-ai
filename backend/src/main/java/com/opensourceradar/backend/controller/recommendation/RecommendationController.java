package com.opensourceradar.backend.controller.recommendation;

import com.opensourceradar.backend.common.ApiResponse;
import com.opensourceradar.backend.common.AppConstants;
import com.opensourceradar.backend.dto.recommendation.BountyRecommendationResponse;
import com.opensourceradar.backend.dto.recommendation.IssueRecommendationResponse;
import com.opensourceradar.backend.dto.recommendation.RecommendationFilter;
import com.opensourceradar.backend.dto.recommendation.RepositoryRecommendationResponse;
import com.opensourceradar.backend.service.recommendation.RecommendationService;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(AppConstants.API_BASE_PATH + "/recommendations")
@RequiredArgsConstructor
public class RecommendationController {

  private static final int DEFAULT_LIMIT = 20;

  private final RecommendationService recommendationService;

  @GetMapping("/issues")
  public ApiResponse<List<IssueRecommendationResponse>> recommendIssues(
      @RequestParam UUID userId,
      @RequestParam(defaultValue = "false") boolean beginnerFriendly,
      @RequestParam(defaultValue = "false") boolean highBountyPotential,
      @RequestParam(defaultValue = "false") boolean lowCompetition,
      @RequestParam(defaultValue = "" + DEFAULT_LIMIT) int limit) {
    RecommendationFilter filter =
        new RecommendationFilter(beginnerFriendly, highBountyPotential, lowCompetition, false);
    return ApiResponse.ok(recommendationService.recommendIssues(userId, filter, limit));
  }

  @GetMapping("/repos")
  public ApiResponse<List<RepositoryRecommendationResponse>> recommendRepositories(
      @RequestParam UUID userId,
      @RequestParam(defaultValue = "false") boolean beginnerFriendly,
      @RequestParam(defaultValue = "false") boolean trending,
      @RequestParam(defaultValue = "" + DEFAULT_LIMIT) int limit) {
    RecommendationFilter filter =
        new RecommendationFilter(beginnerFriendly, false, false, trending);
    return ApiResponse.ok(recommendationService.recommendRepositories(userId, filter, limit));
  }

  @GetMapping("/bounties")
  public ApiResponse<List<BountyRecommendationResponse>> recommendBounties(
      @RequestParam UUID userId,
      @RequestParam(defaultValue = "false") boolean highBountyPotential,
      @RequestParam(defaultValue = "" + DEFAULT_LIMIT) int limit) {
    RecommendationFilter filter =
        new RecommendationFilter(false, highBountyPotential, false, false);
    return ApiResponse.ok(recommendationService.recommendBounties(userId, filter, limit));
  }
}
