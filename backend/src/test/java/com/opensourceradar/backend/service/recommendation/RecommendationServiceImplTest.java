package com.opensourceradar.backend.service.recommendation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import com.opensourceradar.backend.dto.bounty.BountyResponse;
import com.opensourceradar.backend.dto.issue.IssueResponse;
import com.opensourceradar.backend.dto.recommendation.BountyRecommendationResponse;
import com.opensourceradar.backend.dto.recommendation.IssueRecommendationResponse;
import com.opensourceradar.backend.dto.recommendation.RecommendationFilter;
import com.opensourceradar.backend.dto.recommendation.RepositoryRecommendationResponse;
import com.opensourceradar.backend.dto.repository.RepositoryResponse;
import com.opensourceradar.backend.entity.Bounty;
import com.opensourceradar.backend.entity.Issue;
import com.opensourceradar.backend.entity.Label;
import com.opensourceradar.backend.entity.Repository;
import com.opensourceradar.backend.entity.RepositoryMetrics;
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
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;

@ExtendWith(MockitoExtension.class)
class RecommendationServiceImplTest {

  @Mock private IssueRepository issueRepository;

  @Mock private RepositoryRepository repositoryRepository;

  @Mock private BountyRepository bountyRepository;

  @Mock private UserSkillProfileRepository userSkillProfileRepository;

  @Mock private IssueMapper issueMapper;

  @Mock private RepositoryMapper repositoryMapper;

  @Mock private BountyMapper bountyMapper;

  private final ScoringEngine scoringEngine = new ScoringEngine();

  private RecommendationServiceImpl service() {
    return new RecommendationServiceImpl(
        issueRepository,
        repositoryRepository,
        bountyRepository,
        userSkillProfileRepository,
        scoringEngine,
        issueMapper,
        repositoryMapper,
        bountyMapper);
  }

  @Test
  void recommendIssues_ordersByFinalScoreDescending() {
    UUID userId = UUID.randomUUID();
    Repository healthyRepo =
        Repository.builder()
            .metrics(RepositoryMetrics.builder().healthScore(100.0).velocityScore(100.0).build())
            .build();
    Repository unhealthyRepo =
        Repository.builder()
            .metrics(RepositoryMetrics.builder().healthScore(0.0).velocityScore(0.0).build())
            .build();
    Issue strongIssue =
        Issue.builder().repository(healthyRepo).title("strong").labels(Set.of()).build();
    Issue weakIssue =
        Issue.builder().repository(unhealthyRepo).title("weak").labels(Set.of()).build();

    when(userSkillProfileRepository.findByUserId(userId)).thenReturn(Optional.empty());
    when(issueRepository.findByStatus(eq(IssueStatus.OPEN), any()))
        .thenReturn(new PageImpl<>(List.of(weakIssue, strongIssue)));
    when(issueMapper.toResponse(any())).thenAnswer(inv -> stubIssueResponse(inv.getArgument(0)));

    List<IssueRecommendationResponse> result =
        service().recommendIssues(userId, RecommendationFilter.none(), 20);

    assertThat(result).hasSize(2);
    assertThat(result.get(0).issue().title()).isEqualTo("strong");
    assertThat(result.get(1).issue().title()).isEqualTo("weak");
  }

  @Test
  void recommendIssues_respectsLimit() {
    UUID userId = UUID.randomUUID();
    Repository repo = Repository.builder().build();
    Issue issue1 = Issue.builder().repository(repo).title("a").labels(Set.of()).build();
    Issue issue2 = Issue.builder().repository(repo).title("b").labels(Set.of()).build();
    Issue issue3 = Issue.builder().repository(repo).title("c").labels(Set.of()).build();

    when(userSkillProfileRepository.findByUserId(userId)).thenReturn(Optional.empty());
    when(issueRepository.findByStatus(eq(IssueStatus.OPEN), any()))
        .thenReturn(new PageImpl<>(List.of(issue1, issue2, issue3)));
    when(issueMapper.toResponse(any())).thenAnswer(inv -> stubIssueResponse(inv.getArgument(0)));

    List<IssueRecommendationResponse> result =
        service().recommendIssues(userId, RecommendationFilter.none(), 2);

    assertThat(result).hasSize(2);
  }

  @Test
  void recommendIssues_beginnerFriendlyFilter_excludesNonBeginnerIssues() {
    UUID userId = UUID.randomUUID();
    Repository repo = Repository.builder().build();
    Label beginnerLabel = Label.builder().name("good first issue").build();
    Issue beginnerIssue =
        Issue.builder().repository(repo).title("beginner").labels(Set.of(beginnerLabel)).build();
    Issue advancedIssue =
        Issue.builder().repository(repo).title("advanced").labels(Set.of()).build();

    when(userSkillProfileRepository.findByUserId(userId)).thenReturn(Optional.empty());
    when(issueRepository.findByStatus(eq(IssueStatus.OPEN), any()))
        .thenReturn(new PageImpl<>(List.of(beginnerIssue, advancedIssue)));
    when(issueMapper.toResponse(any())).thenAnswer(inv -> stubIssueResponse(inv.getArgument(0)));

    List<IssueRecommendationResponse> result =
        service().recommendIssues(userId, new RecommendationFilter(true, false, false, false), 20);

    assertThat(result).hasSize(1);
    assertThat(result.get(0).issue().title()).isEqualTo("beginner");
  }

  @Test
  void recommendRepositories_trendingFilter_excludesLowActivityRepos() {
    UUID userId = UUID.randomUUID();
    Repository trendingRepo =
        Repository.builder()
            .fullName("acme/trending")
            .metrics(RepositoryMetrics.builder().velocityScore(90.0).build())
            .build();
    Repository staleRepo =
        Repository.builder()
            .fullName("acme/stale")
            .metrics(RepositoryMetrics.builder().velocityScore(10.0).build())
            .build();

    when(userSkillProfileRepository.findByUserId(userId)).thenReturn(Optional.empty());
    when(repositoryRepository.findByArchivedFalse(any()))
        .thenReturn(new PageImpl<>(List.of(staleRepo, trendingRepo)));
    when(repositoryMapper.toResponse(any()))
        .thenAnswer(inv -> stubRepositoryResponse(inv.getArgument(0)));

    List<RepositoryRecommendationResponse> result =
        service()
            .recommendRepositories(userId, new RecommendationFilter(false, false, false, true), 20);

    assertThat(result).hasSize(1);
    assertThat(result.get(0).repository().fullName()).isEqualTo("acme/trending");
  }

  @Test
  void recommendBounties_highBountyPotentialFilter_excludesLowAmountBounties() {
    UUID userId = UUID.randomUUID();
    Bounty bigBounty = Bounty.builder().amount(new BigDecimal("500")).build();
    Bounty smallBounty = Bounty.builder().amount(new BigDecimal("5")).build();

    when(userSkillProfileRepository.findByUserId(userId)).thenReturn(Optional.empty());
    when(bountyRepository.findByStatus(eq(BountyStatus.OPEN), any()))
        .thenReturn(new PageImpl<>(List.of(smallBounty, bigBounty)));
    when(bountyMapper.toResponse(any())).thenAnswer(inv -> stubBountyResponse(inv.getArgument(0)));

    List<BountyRecommendationResponse> result =
        service()
            .recommendBounties(userId, new RecommendationFilter(false, true, false, false), 20);

    assertThat(result).hasSize(1);
    assertThat(result.get(0).bounty().amount()).isEqualByComparingTo(new BigDecimal("500"));
  }

  private IssueResponse stubIssueResponse(Issue issue) {
    return new IssueResponse(
        issue.getId(),
        issue.getNumber(),
        issue.getTitle(),
        null,
        null,
        null,
        issue.getStatus(),
        issue.getDifficulty(),
        null,
        null,
        null);
  }

  private RepositoryResponse stubRepositoryResponse(Repository repository) {
    return new RepositoryResponse(
        repository.getId(),
        repository.getName(),
        repository.getFullName(),
        null,
        null,
        repository.getStars(),
        repository.getForks(),
        null,
        null,
        null);
  }

  private BountyResponse stubBountyResponse(Bounty bounty) {
    return new BountyResponse(
        bounty.getId(),
        bounty.getAmount(),
        bounty.getCurrency(),
        bounty.getStatus(),
        null,
        null,
        null,
        null,
        null);
  }
}
