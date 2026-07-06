package com.opensourceradar.backend.service.recommendation;

import com.opensourceradar.backend.dto.recommendation.BountyRecommendationResponse;
import com.opensourceradar.backend.dto.recommendation.IssueRecommendationResponse;
import com.opensourceradar.backend.dto.recommendation.RecommendationFilter;
import com.opensourceradar.backend.dto.recommendation.RepositoryRecommendationResponse;
import com.opensourceradar.backend.dto.recommendation.ScoreBreakdown;
import com.opensourceradar.backend.entity.Bounty;
import com.opensourceradar.backend.entity.Issue;
import com.opensourceradar.backend.entity.Repository;
import com.opensourceradar.backend.entity.UserSkillProfile;
import com.opensourceradar.backend.enums.BountyStatus;
import com.opensourceradar.backend.enums.IssueStatus;
import com.opensourceradar.backend.mapper.BountyMapper;
import com.opensourceradar.backend.mapper.IssueMapper;
import com.opensourceradar.backend.mapper.RepositoryMapper;
import com.opensourceradar.backend.repository.BountyRepository;
import com.opensourceradar.backend.repository.IssueRepository;
import com.opensourceradar.backend.repository.RepositoryRepository;
import com.opensourceradar.backend.repository.UserSkillProfileRepository;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Fetches a bounded candidate pool (freshest {@value #CANDIDATE_POOL_SIZE} rows by updatedAt/
 * postedAt) rather than the entire table, scores each candidate with {@link ScoringEngine}, then
 * filters/sorts/truncates in memory. That in-memory step is the right tradeoff at this data volume;
 * a search index or DB-level scoring would only be worth the added complexity once the candidate
 * tables are large enough that a 500-row fetch stops being cheap.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RecommendationServiceImpl implements RecommendationService {

  private static final int CANDIDATE_POOL_SIZE = 500;
  private static final double BEGINNER_THRESHOLD = 60.0;
  private static final double TRENDING_THRESHOLD = 60.0;
  private static final int LOW_COMPETITION_MAX_CONTRIBUTIONS = 2;
  private static final BigDecimal HIGH_BOUNTY_AMOUNT_THRESHOLD = new BigDecimal("100");

  private final IssueRepository issueRepository;
  private final RepositoryRepository repositoryRepository;
  private final BountyRepository bountyRepository;
  private final UserSkillProfileRepository userSkillProfileRepository;
  private final ScoringEngine scoringEngine;
  private final IssueMapper issueMapper;
  private final RepositoryMapper repositoryMapper;
  private final BountyMapper bountyMapper;

  @Override
  public List<IssueRecommendationResponse> recommendIssues(
      UUID userId, RecommendationFilter filter, int limit) {
    UserSkillProfile profile = resolveProfile(userId);
    List<Issue> candidates =
        issueRepository
            .findByStatus(
                IssueStatus.OPEN,
                PageRequest.of(0, CANDIDATE_POOL_SIZE, Sort.by(Sort.Direction.DESC, "updatedAt")))
            .getContent();

    return candidates.stream()
        .map(issue -> Map.entry(issue, scoringEngine.scoreIssue(profile, issue)))
        .filter(entry -> passesIssueFilters(entry.getKey(), entry.getValue(), filter))
        .sorted(byFinalScoreDescending())
        .limit(limit)
        .map(
            entry ->
                new IssueRecommendationResponse(
                    issueMapper.toResponse(entry.getKey()), entry.getValue()))
        .toList();
  }

  @Override
  public List<RepositoryRecommendationResponse> recommendRepositories(
      UUID userId, RecommendationFilter filter, int limit) {
    UserSkillProfile profile = resolveProfile(userId);
    List<Repository> candidates =
        repositoryRepository
            .findByArchivedFalse(
                PageRequest.of(0, CANDIDATE_POOL_SIZE, Sort.by(Sort.Direction.DESC, "updatedAt")))
            .getContent();

    return candidates.stream()
        .map(
            repository -> Map.entry(repository, scoringEngine.scoreRepository(profile, repository)))
        .filter(entry -> passesRepositoryFilters(entry.getValue(), filter))
        .sorted(byFinalScoreDescending())
        .limit(limit)
        .map(
            entry ->
                new RepositoryRecommendationResponse(
                    repositoryMapper.toResponse(entry.getKey()), entry.getValue()))
        .toList();
  }

  @Override
  public List<BountyRecommendationResponse> recommendBounties(
      UUID userId, RecommendationFilter filter, int limit) {
    UserSkillProfile profile = resolveProfile(userId);
    List<Bounty> candidates =
        bountyRepository
            .findByStatus(
                BountyStatus.OPEN,
                PageRequest.of(0, CANDIDATE_POOL_SIZE, Sort.by(Sort.Direction.DESC, "postedAt")))
            .getContent();

    return candidates.stream()
        .map(bounty -> Map.entry(bounty, scoringEngine.scoreBounty(profile, bounty)))
        .filter(entry -> passesBountyFilters(entry.getKey(), filter))
        .sorted(byFinalScoreDescending())
        .limit(limit)
        .map(
            entry ->
                new BountyRecommendationResponse(
                    bountyMapper.toResponse(entry.getKey()), entry.getValue()))
        .toList();
  }

  private UserSkillProfile resolveProfile(UUID userId) {
    return userSkillProfileRepository.findByUserId(userId).orElse(null);
  }

  private boolean passesIssueFilters(
      Issue issue, ScoreBreakdown score, RecommendationFilter filter) {
    if (filter.beginnerFriendly() && score.beginnerFriendlinessScore() < BEGINNER_THRESHOLD) {
      return false;
    }
    if (filter.lowCompetition()) {
      int contributionCount =
          issue.getContributions() == null ? 0 : issue.getContributions().size();
      if (contributionCount > LOW_COMPETITION_MAX_CONTRIBUTIONS) {
        return false;
      }
    }
    if (filter.highBountyPotential()) {
      boolean hasOpenBounty =
          bountyRepository
              .findByIssueId(issue.getId())
              .filter(bounty -> bounty.getStatus() == BountyStatus.OPEN)
              .isPresent();
      if (!hasOpenBounty) {
        return false;
      }
    }
    return true;
  }

  private boolean passesRepositoryFilters(ScoreBreakdown score, RecommendationFilter filter) {
    if (filter.beginnerFriendly() && score.beginnerFriendlinessScore() < BEGINNER_THRESHOLD) {
      return false;
    }
    return !filter.trending() || score.activityScore() >= TRENDING_THRESHOLD;
  }

  private boolean passesBountyFilters(Bounty bounty, RecommendationFilter filter) {
    return !filter.highBountyPotential()
        || bounty.getAmount().compareTo(HIGH_BOUNTY_AMOUNT_THRESHOLD) >= 0;
  }

  private <T> Comparator<Map.Entry<T, ScoreBreakdown>> byFinalScoreDescending() {
    return Comparator.comparingDouble(
            (Map.Entry<T, ScoreBreakdown> entry) -> entry.getValue().finalScore())
        .reversed();
  }
}
