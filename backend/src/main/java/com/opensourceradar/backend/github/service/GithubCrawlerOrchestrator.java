package com.opensourceradar.backend.github.service;

import com.opensourceradar.backend.entity.Issue;
import com.opensourceradar.backend.entity.PullRequest;
import com.opensourceradar.backend.entity.Repository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/** Runs the full pipeline (discover -> scan issues -> scan PRs -> analyze) for a repository. */
@Service
@Slf4j
@RequiredArgsConstructor
public class GithubCrawlerOrchestrator {

  /**
   * Each repository's pipeline already fans out into several concurrent issue/PR persists (see the
   * scanner services' own concurrency limits), so the outer per-repository concurrency is kept low
   * to avoid multiplying that fan-out across many repositories at once during an org/user scan.
   */
  private static final int REPO_PIPELINE_CONCURRENCY = 2;

  private final GithubRepositoryDiscoveryService discoveryService;
  private final GithubIssueScannerService issueScannerService;
  private final GithubPullRequestScannerService pullRequestScannerService;
  private final GithubRepositoryAnalyzerService analyzerService;

  public Mono<Repository> scanRepository(String owner, String repoName) {
    return discoveryService.discoverRepository(owner, repoName).flatMap(this::runFullPipeline);
  }

  public Flux<Repository> scanOrganization(String org) {
    return discoveryService
        .discoverOrganizationRepositories(org)
        .flatMap(this::runFullPipeline, REPO_PIPELINE_CONCURRENCY);
  }

  public Flux<Repository> scanGithubUser(String username) {
    return discoveryService
        .discoverUserRepositories(username)
        .flatMap(this::runFullPipeline, REPO_PIPELINE_CONCURRENCY);
  }

  /** Re-scans a repository already known to us (used by the daily refresh scheduler). */
  public Mono<Repository> refreshRepository(Repository repository) {
    String[] ownerAndName = repository.getFullName().split("/", 2);
    return scanRepository(ownerAndName[0], ownerAndName[1]);
  }

  /** Re-scans only issues for a repository already known to us (used by the hourly scheduler). */
  public Mono<Repository> refreshIssuesOnly(Repository repository) {
    return issueScannerService.scanIssues(repository).collectList().thenReturn(repository);
  }

  private Mono<Repository> runFullPipeline(Repository repository) {
    Mono<List<Issue>> issuesMono = issueScannerService.scanIssues(repository).collectList();
    Mono<List<PullRequest>> pullRequestsMono =
        pullRequestScannerService.scanPullRequests(repository).collectList();

    return Mono.zip(issuesMono, pullRequestsMono)
        .flatMap(tuple -> analyzerService.analyze(repository, tuple.getT1(), tuple.getT2()))
        .doOnError(
            error ->
                log.error(
                    "Scan pipeline failed for {}: {}",
                    repository.getFullName(),
                    error.getMessage()))
        .thenReturn(repository);
  }
}
