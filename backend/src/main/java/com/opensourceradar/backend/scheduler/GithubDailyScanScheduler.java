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

/** Full pipeline refresh (discovery + issues + PRs + analysis) for every tracked repository. */
@Component
@Slf4j
@RequiredArgsConstructor
public class GithubDailyScanScheduler {

  private final RepositoryRepository repositoryRepository;
  private final GithubCrawlerOrchestrator crawlerOrchestrator;
  private final GithubRateLimitGuard rateLimitGuard;

  @Scheduled(cron = "${github.scheduler.daily-scan-cron}")
  public void runDailyScan() {
    rateLimitGuard
        .hasSufficientQuota()
        .filter(Boolean::booleanValue)
        .flatMapMany(
            sufficient ->
                Mono.fromCallable(repositoryRepository::findAll)
                    .subscribeOn(Schedulers.boundedElastic())
                    .flatMapMany(Flux::fromIterable))
        .concatMap(crawlerOrchestrator::refreshRepository)
        .doOnComplete(() -> log.info("Daily GitHub scan complete"))
        .subscribe(
            repo -> log.debug("Refreshed {}", repo.getFullName()),
            error -> log.error("Daily GitHub scan failed", error));
  }
}
