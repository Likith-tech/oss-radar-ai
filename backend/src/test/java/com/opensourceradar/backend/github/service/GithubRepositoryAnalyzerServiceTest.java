package com.opensourceradar.backend.github.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.opensourceradar.backend.entity.Issue;
import com.opensourceradar.backend.entity.Label;
import com.opensourceradar.backend.entity.PullRequest;
import com.opensourceradar.backend.entity.Repository;
import com.opensourceradar.backend.enums.IssueStatus;
import com.opensourceradar.backend.github.client.GithubRestClient;
import com.opensourceradar.backend.github.dto.GithubCommitDto;
import com.opensourceradar.backend.github.dto.GithubContributorDto;
import com.opensourceradar.backend.github.dto.GithubReleaseDto;
import com.opensourceradar.backend.repository.RepositoryMetricsRepository;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Schedulers;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class GithubRepositoryAnalyzerServiceTest {

  @Mock private GithubRestClient githubRestClient;

  @Mock private RepositoryMetricsRepository repositoryMetricsRepository;

  private GithubRepositoryAnalyzerService analyzerService;

  @BeforeEach
  void setUp() {
    analyzerService =
        new GithubRepositoryAnalyzerService(
            githubRestClient, repositoryMetricsRepository, Schedulers.immediate());
  }

  @Test
  void analyze_computesScoresFromRealSignals() {
    Repository repository =
        Repository.builder()
            .id(UUID.randomUUID())
            .fullName("acme/radar")
            .stars(1000)
            .forks(100)
            .watchersCount(50)
            .subscribersCount(30)
            .archived(false)
            .build();

    Label beginnerLabel = Label.builder().name("good first issue").build();
    Issue openBeginnerIssue =
        Issue.builder().status(IssueStatus.OPEN).labels(Set.of(beginnerLabel)).build();
    Issue openOtherIssue = Issue.builder().status(IssueStatus.OPEN).labels(Set.of()).build();
    Issue closedRecentIssue =
        Issue.builder()
            .status(IssueStatus.CLOSED)
            .closedAt(Instant.now().minus(1, ChronoUnit.DAYS))
            .build();

    PullRequest mergedRecentPr =
        PullRequest.builder()
            .merged(true)
            .mergedAt(Instant.now().minus(2, ChronoUnit.DAYS))
            .build();
    PullRequest openPr = PullRequest.builder().merged(false).build();

    when(githubRestClient.listContributors("acme", "radar"))
        .thenReturn(
            Flux.just(
                new GithubContributorDto("dev1", 1L, 50),
                new GithubContributorDto("dev2", 2L, 10)));
    when(githubRestClient.listReleases("acme", "radar"))
        .thenReturn(
            Flux.just(
                new GithubReleaseDto(1L, "v1.0", "v1.0", false, false, Instant.now(), "url")));
    when(githubRestClient.listCommits("acme", "radar"))
        .thenReturn(
            Flux.just(
                new GithubCommitDto(
                    "sha1",
                    new GithubCommitDto.GithubCommitDetail(
                        new GithubCommitDto.GithubCommitAuthor(
                            "dev1", Instant.now().minus(1, ChronoUnit.DAYS)),
                        "msg"))));
    when(repositoryMetricsRepository.findByRepositoryId(repository.getId()))
        .thenReturn(Optional.empty());
    when(repositoryMetricsRepository.save(any()))
        .thenAnswer(invocation -> invocation.getArgument(0));

    StepVerifier.create(
            analyzerService.analyze(
                repository,
                List.of(openBeginnerIssue, openOtherIssue, closedRecentIssue),
                List.of(mergedRecentPr, openPr)))
        .assertNext(
            metrics -> {
              assertThat(metrics.getContributorsCount()).isEqualTo(2);
              assertThat(metrics.getReleasesCount()).isEqualTo(1);
              assertThat(metrics.getHealthScore()).isBetween(0.0, 100.0);
              assertThat(metrics.getBeginnerFriendlinessScore()).isGreaterThan(0.0);
              assertThat(metrics.getContributionScore()).isEqualTo(50.0);
              assertThat(metrics.getMaintenanceScore()).isGreaterThan(90.0);
            })
        .verifyComplete();
  }

  @Test
  void analyze_archivedRepository_hasZeroMaintenanceScore() {
    Repository repository =
        Repository.builder()
            .id(UUID.randomUUID())
            .fullName("acme/old")
            .archived(true)
            .stars(0)
            .forks(0)
            .watchersCount(0)
            .subscribersCount(0)
            .build();

    when(githubRestClient.listContributors("acme", "old")).thenReturn(Flux.empty());
    when(githubRestClient.listReleases("acme", "old")).thenReturn(Flux.empty());
    when(githubRestClient.listCommits("acme", "old")).thenReturn(Flux.empty());
    when(repositoryMetricsRepository.findByRepositoryId(repository.getId()))
        .thenReturn(Optional.empty());
    when(repositoryMetricsRepository.save(any()))
        .thenAnswer(invocation -> invocation.getArgument(0));

    StepVerifier.create(analyzerService.analyze(repository, List.of(), List.of()))
        .assertNext(metrics -> assertThat(metrics.getMaintenanceScore()).isZero())
        .verifyComplete();
  }
}
