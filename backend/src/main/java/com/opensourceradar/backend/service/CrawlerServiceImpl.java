package com.opensourceradar.backend.service;

import com.opensourceradar.backend.entity.Repository;
import com.opensourceradar.backend.entity.Source;
import com.opensourceradar.backend.enums.RepositorySource;
import com.opensourceradar.backend.exception.ResourceNotFoundException;
import com.opensourceradar.backend.github.service.GithubCrawlerOrchestrator;
import com.opensourceradar.backend.repository.RepositoryRepository;
import com.opensourceradar.backend.repository.SourceRepository;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * Only GitHub-backed sources can actually be crawled today (Algora/Polar.sh/IssueHunt ingestion
 * lands in a later phase); non-GitHub sources are logged and skipped rather than silently faked.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class CrawlerServiceImpl implements CrawlerService {

  private final SourceRepository sourceRepository;
  private final RepositoryRepository repositoryRepository;
  private final GithubCrawlerOrchestrator githubCrawlerOrchestrator;

  @Override
  @Async("taskExecutor")
  public void crawlSource(UUID sourceId) {
    Source source =
        sourceRepository
            .findById(sourceId)
            .orElseThrow(() -> new ResourceNotFoundException("Source not found: " + sourceId));

    if (source.getType() != RepositorySource.GITHUB) {
      log.info(
          "Source '{}' ({}) has no crawler implemented yet; skipping",
          source.getName(),
          source.getType());
      return;
    }

    List<Repository> repositories =
        repositoryRepository.findAll().stream()
            .filter(repo -> repo.getSource() != null && sourceId.equals(repo.getSource().getId()))
            .toList();
    refreshAll(repositories);
  }

  @Override
  @Async("taskExecutor")
  public void crawlAllActiveSources() {
    refreshAll(repositoryRepository.findAll());
  }

  private void refreshAll(List<Repository> repositories) {
    for (Repository repository : repositories) {
      try {
        githubCrawlerOrchestrator.refreshRepository(repository).block();
      } catch (RuntimeException e) {
        log.error("Failed to refresh {}: {}", repository.getFullName(), e.getMessage());
      }
    }
  }
}
