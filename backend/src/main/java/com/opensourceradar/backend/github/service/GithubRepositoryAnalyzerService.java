package com.opensourceradar.backend.github.service;

import com.opensourceradar.backend.entity.Issue;
import com.opensourceradar.backend.entity.PullRequest;
import com.opensourceradar.backend.entity.Repository;
import com.opensourceradar.backend.entity.RepositoryMetrics;
import com.opensourceradar.backend.enums.IssueStatus;
import com.opensourceradar.backend.github.client.GithubRestClient;
import com.opensourceradar.backend.repository.RepositoryMetricsRepository;
import com.opensourceradar.backend.util.DateUtils;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Scheduler;

/**
 * Computes repository health signals from data already scanned this run (issues, pull requests)
 * plus three additional GitHub calls (contributors, releases, latest commit) that aren't covered by
 * the issue/PR scanners. All scores are 0-100 and derived from real, observable signals — there is
 * no placeholder/random scoring here.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class GithubRepositoryAnalyzerService {

  private static final String MODEL_VERSION = "v1";
  private static final int VELOCITY_WINDOW_DAYS = 30;
  private static final Set<String> BEGINNER_LABEL_KEYWORDS =
      Set.of(
          "good first issue",
          "good-first-issue",
          "help wanted",
          "help-wanted",
          "beginner",
          "starter");

  private final GithubRestClient githubRestClient;
  private final RepositoryMetricsRepository repositoryMetricsRepository;
  private final Scheduler githubDbWriteScheduler;

  public Mono<RepositoryMetrics> analyze(
      Repository repository, List<Issue> issues, List<PullRequest> pullRequests) {
    String[] ownerAndName = repository.getFullName().split("/", 2);
    String owner = ownerAndName[0];
    String repoName = ownerAndName[1];

    Mono<Integer> contributorsCountMono =
        githubRestClient.listContributors(owner, repoName).count().map(Long::intValue);
    Mono<Integer> releasesCountMono =
        githubRestClient.listReleases(owner, repoName).count().map(Long::intValue);
    Mono<Instant> latestCommitMono =
        githubRestClient
            .listCommits(owner, repoName)
            .next()
            .map(commit -> commit.commit().author().date())
            .defaultIfEmpty(Instant.EPOCH);

    return Mono.zip(contributorsCountMono, releasesCountMono, latestCommitMono)
        .flatMap(
            tuple ->
                Mono.fromCallable(
                        () ->
                            persistMetrics(
                                repository,
                                issues,
                                pullRequests,
                                tuple.getT1(),
                                tuple.getT2(),
                                tuple.getT3().equals(Instant.EPOCH) ? null : tuple.getT3()))
                    .subscribeOn(githubDbWriteScheduler));
  }

  private RepositoryMetrics persistMetrics(
      Repository repository,
      List<Issue> issues,
      List<PullRequest> pullRequests,
      int contributorsCount,
      int releasesCount,
      Instant latestCommitAt) {
    double popularity = computePopularity(repository);
    double community = computeCommunity(repository, contributorsCount);
    double maintenance = computeMaintenance(repository, latestCommitAt);
    double contribution = computeContribution(pullRequests);
    double velocity = computeVelocity(issues, pullRequests);
    double beginnerFriendliness = computeBeginnerFriendliness(issues);
    double health =
        (popularity + community + maintenance + contribution + velocity + beginnerFriendliness)
            / 6.0;

    RepositoryMetrics metrics =
        repositoryMetricsRepository
            .findByRepositoryId(repository.getId())
            .orElseGet(() -> RepositoryMetrics.builder().repository(repository).build());

    metrics.setPopularityScore(popularity);
    metrics.setCommunityScore(community);
    metrics.setMaintenanceScore(maintenance);
    metrics.setContributionScore(contribution);
    metrics.setVelocityScore(velocity);
    metrics.setBeginnerFriendlinessScore(beginnerFriendliness);
    metrics.setHealthScore(health);
    metrics.setContributorsCount(contributorsCount);
    metrics.setReleasesCount(releasesCount);
    metrics.setLatestCommitAt(latestCommitAt);
    metrics.setComputedAt(Instant.now());
    metrics.setModelVersion(MODEL_VERSION);

    RepositoryMetrics saved = repositoryMetricsRepository.save(metrics);
    log.info("Computed health score {} for {}", saved.getHealthScore(), repository.getFullName());
    return saved;
  }

  private double computePopularity(Repository repository) {
    double score =
        Math.log10(repository.getStars() + 1) * 25
            + Math.log10(repository.getForks() + 1) * 15
            + Math.log10(repository.getSubscribersCount() + 1) * 10;
    return clamp(score);
  }

  private double computeCommunity(Repository repository, int contributorsCount) {
    double score =
        Math.log10(contributorsCount + 1) * 40 + Math.log10(repository.getWatchersCount() + 1) * 10;
    return clamp(score);
  }

  private double computeMaintenance(Repository repository, Instant latestCommitAt) {
    if (repository.isArchived() || latestCommitAt == null) {
      return 0.0;
    }
    long daysSinceLastCommit = DateUtils.daysBetween(latestCommitAt, Instant.now());
    return clamp(100 - (daysSinceLastCommit / 3.65));
  }

  private double computeContribution(List<PullRequest> pullRequests) {
    if (pullRequests.isEmpty()) {
      return 50.0;
    }
    long merged = pullRequests.stream().filter(PullRequest::isMerged).count();
    return clamp((merged / (double) pullRequests.size()) * 100);
  }

  private double computeVelocity(List<Issue> issues, List<PullRequest> pullRequests) {
    Instant cutoff = Instant.now().minus(VELOCITY_WINDOW_DAYS, ChronoUnit.DAYS);
    long recentlyClosedIssues =
        issues.stream()
            .filter(issue -> issue.getClosedAt() != null && issue.getClosedAt().isAfter(cutoff))
            .count();
    long recentlyMergedPrs =
        pullRequests.stream()
            .filter(pr -> pr.getMergedAt() != null && pr.getMergedAt().isAfter(cutoff))
            .count();
    return clamp((recentlyClosedIssues + recentlyMergedPrs) * 5.0);
  }

  private double computeBeginnerFriendliness(List<Issue> issues) {
    long openCount = issues.stream().filter(issue -> issue.getStatus() == IssueStatus.OPEN).count();
    if (openCount == 0) {
      return 0.0;
    }
    long beginnerLabeled =
        issues.stream()
            .filter(issue -> issue.getStatus() == IssueStatus.OPEN)
            .filter(this::hasBeginnerLabel)
            .count();
    return clamp((beginnerLabeled / (double) openCount) * 200);
  }

  private boolean hasBeginnerLabel(Issue issue) {
    if (issue.getLabels() == null) {
      return false;
    }
    return issue.getLabels().stream()
        .map(label -> label.getName().toLowerCase(Locale.ROOT))
        .anyMatch(name -> BEGINNER_LABEL_KEYWORDS.stream().anyMatch(name::contains));
  }

  private double clamp(double value) {
    return Math.max(0.0, Math.min(100.0, value));
  }
}
