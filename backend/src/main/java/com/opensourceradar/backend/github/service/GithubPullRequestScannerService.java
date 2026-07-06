package com.opensourceradar.backend.github.service;

import com.opensourceradar.backend.entity.PullRequest;
import com.opensourceradar.backend.entity.Repository;
import com.opensourceradar.backend.github.client.GithubRestClient;
import com.opensourceradar.backend.github.config.GithubProperties;
import com.opensourceradar.backend.github.dto.GithubPullRequestDto;
import com.opensourceradar.backend.github.dto.GithubReviewDto;
import com.opensourceradar.backend.github.mapper.GithubPullRequestEntityMapper;
import com.opensourceradar.backend.repository.PullRequestRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Scheduler;

@Service
@Slf4j
@RequiredArgsConstructor
public class GithubPullRequestScannerService {

  private static final String STATE_CHANGES_REQUESTED = "CHANGES_REQUESTED";
  private static final String STATE_APPROVED = "APPROVED";
  private static final String STATE_PENDING = "PENDING";

  /**
   * See ISSUE_PERSIST_CONCURRENCY in GithubIssueScannerService — same connection-pool constraint.
   */
  private static final int PR_SCAN_CONCURRENCY = 4;

  private final GithubRestClient githubRestClient;
  private final GithubPullRequestEntityMapper pullRequestEntityMapper;
  private final PullRequestRepository pullRequestRepository;
  private final GithubProperties properties;
  private final Scheduler githubDbWriteScheduler;

  public Flux<PullRequest> scanPullRequests(Repository repository) {
    String[] ownerAndName = repository.getFullName().split("/", 2);
    String owner = ownerAndName[0];
    String repoName = ownerAndName[1];

    Flux<GithubPullRequestDto> pullRequests =
        GithubScanLimiter.capWithWarning(
            githubRestClient.listAllPullRequests(owner, repoName),
            properties.getLimits().getMaxPullRequestsPerRepo(),
            "Pull requests for " + repository.getFullName());

    return pullRequests.flatMap(
        dto ->
            persistPullRequest(dto, repository)
                .flatMap(pr -> attachReviewSummary(owner, repoName, dto.number(), pr)),
        PR_SCAN_CONCURRENCY);
  }

  private Mono<PullRequest> persistPullRequest(GithubPullRequestDto dto, Repository repository) {
    return Mono.fromCallable(
            () -> {
              PullRequest pr =
                  pullRequestRepository.findByGithubPullRequestId(dto.id()).orElse(null);
              if (pr == null) {
                pr = pullRequestEntityMapper.toEntity(dto);
              } else {
                pullRequestEntityMapper.updateEntityFromDto(dto, pr);
                pr.setRequestedReviewerLogins(
                    pullRequestEntityMapper.mapReviewers(dto.requestedReviewers()));
              }
              pr.setRepository(repository);
              return pullRequestRepository.save(pr);
            })
        .subscribeOn(githubDbWriteScheduler);
  }

  private Mono<PullRequest> attachReviewSummary(
      String owner, String repo, int number, PullRequest pr) {
    return githubRestClient
        .listReviews(owner, repo, number)
        .collectList()
        .flatMap(
            reviews ->
                Mono.fromCallable(
                        () -> {
                          applyReviewSummary(pr, reviews);
                          return pullRequestRepository.save(pr);
                        })
                    .subscribeOn(githubDbWriteScheduler));
  }

  private void applyReviewSummary(PullRequest pr, List<GithubReviewDto> reviews) {
    pr.setReviewCount(reviews.size());
    boolean anyChangesRequested =
        reviews.stream().anyMatch(r -> STATE_CHANGES_REQUESTED.equalsIgnoreCase(r.state()));
    boolean anyApproved =
        reviews.stream().anyMatch(r -> STATE_APPROVED.equalsIgnoreCase(r.state()));
    if (anyChangesRequested) {
      pr.setReviewStatus(STATE_CHANGES_REQUESTED);
    } else if (anyApproved) {
      pr.setReviewStatus(STATE_APPROVED);
    } else {
      pr.setReviewStatus(STATE_PENDING);
    }
    log.debug(
        "Scanned PR review summary: {} reviews, status={}",
        pr.getReviewCount(),
        pr.getReviewStatus());
  }
}
