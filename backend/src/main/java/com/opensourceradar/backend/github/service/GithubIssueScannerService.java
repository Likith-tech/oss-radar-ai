package com.opensourceradar.backend.github.service;

import com.opensourceradar.backend.entity.Issue;
import com.opensourceradar.backend.entity.Label;
import com.opensourceradar.backend.entity.Repository;
import com.opensourceradar.backend.github.client.GithubRestClient;
import com.opensourceradar.backend.github.config.GithubProperties;
import com.opensourceradar.backend.github.dto.GithubIssueDto;
import com.opensourceradar.backend.github.dto.GithubLabelDto;
import com.opensourceradar.backend.github.mapper.GithubIssueEntityMapper;
import com.opensourceradar.backend.repository.IssueRepository;
import com.opensourceradar.backend.repository.LabelRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Scheduler;

/**
 * GitHub's issues endpoint also returns pull requests (they share the same underlying numbering);
 * {@link GithubIssueDto#isPullRequest()} filters those out before persisting, since PRs are scanned
 * separately by GithubPullRequestScannerService.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class GithubIssueScannerService {

  /**
   * Some repositories (e.g. octocat/Hello-World) have tens of thousands of issues from tutorial
   * traffic. Reactor's flatMap defaults to 256-way concurrency, which fans out far more concurrent
   * blocking JDBC writes than the connection pool can serve, surfacing as HikariCP "Interrupted
   * during connection acquisition" errors. Bounding concurrency here keeps it well under the pool
   * size regardless of repository size; the dedicated githubDbWriteScheduler additionally caps
   * total concurrent DB writes across all scanners (see GithubPersistenceSchedulerConfig).
   */
  private static final int ISSUE_PERSIST_CONCURRENCY = 4;

  private final GithubRestClient githubRestClient;
  private final GithubIssueEntityMapper issueEntityMapper;
  private final IssueRepository issueRepository;
  private final LabelRepository labelRepository;
  private final GithubProperties properties;
  private final Scheduler githubDbWriteScheduler;

  public Flux<Issue> scanIssues(Repository repository) {
    String[] ownerAndName = repository.getFullName().split("/", 2);
    String owner = ownerAndName[0];
    String repoName = ownerAndName[1];

    Flux<GithubIssueDto> issues =
        githubRestClient.listAllIssues(owner, repoName).filter(dto -> !dto.isPullRequest());

    return GithubScanLimiter.capWithWarning(
            issues,
            properties.getLimits().getMaxIssuesPerRepo(),
            "Issues for " + repository.getFullName())
        .flatMap(
            dto ->
                Mono.fromCallable(() -> persistIssue(dto, repository))
                    .subscribeOn(githubDbWriteScheduler),
            ISSUE_PERSIST_CONCURRENCY);
  }

  private Issue persistIssue(GithubIssueDto dto, Repository repository) {
    Issue issue = issueRepository.findByGithubIssueId(dto.id()).orElse(null);
    if (issue == null) {
      issue = issueEntityMapper.toEntity(dto);
    } else {
      issueEntityMapper.updateEntityFromDto(dto, issue);
    }
    issue.setRepository(repository);
    issue.setLabels(resolveLabels(dto.labels()));

    Issue saved = issueRepository.save(issue);
    log.debug("Scanned issue {}#{} (id={})", repository.getFullName(), dto.number(), saved.getId());
    return saved;
  }

  private Set<Label> resolveLabels(List<GithubLabelDto> labelDtos) {
    if (labelDtos == null || labelDtos.isEmpty()) {
      return new HashSet<>();
    }
    Set<Label> labels = new HashSet<>();
    for (GithubLabelDto dto : labelDtos) {
      Label label =
          labelRepository
              .findByName(dto.name())
              .orElseGet(
                  () ->
                      labelRepository.save(
                          Label.builder()
                              .name(dto.name())
                              .color(dto.color())
                              .description(dto.description())
                              .build()));
      labels.add(label);
    }
    return labels;
  }
}
