package com.opensourceradar.backend.scheduler;

import com.opensourceradar.backend.github.service.GithubCrawlerOrchestrator;
import com.opensourceradar.backend.github.service.GithubRateLimitGuard;
import com.opensourceradar.backend.repository.RepositoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

/** Lightweight issues-only refresh, run more frequently than the full daily scan. */
@Component
@Slf4j
@RequiredArgsConstructor
public class GithubHourlyScanScheduler {

  private final RepositoryRepository repositoryRepository;
  private final GithubCrawlerOrchestrator crawlerOrchestrator;
  private final GithubRateLimitGuard rateLimitGuard;

  @Scheduled(cron = "${github.scheduler.hourly-scan-cron}")
  public void runHourlyIssueRefresh() {
    rateLimitGuard
        .hasSufficientQuota()
        .filter(Boolean::booleanValue)
        .flatMapMany(
            sufficient ->
                Mono.fromCallable(repositoryRepository::findAll)
                    .subscribeOn(Schedulers.boundedElastic())
                    .flatMapMany(Flux::fromIterable))
        .concatMap(crawlerOrchestrator::refreshIssuesOnly)
        .doOnComplete(() -> log.info("Hourly GitHub issue refresh complete"))
        .subscribe(
            repo -> log.debug("Refreshed issues for {}", repo.getFullName()),
            error -> log.error("Hourly GitHub issue refresh failed", error));
  }
}
