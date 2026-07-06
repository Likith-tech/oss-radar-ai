package com.opensourceradar.backend.github.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.core.scheduler.Scheduler;
import reactor.core.scheduler.Schedulers;

/**
 * Dedicated, fixed-size thread pool for GitHub-scan DB writes. The scanner services' flatMap
 * concurrency limits bound how many persist operations are in flight per stage, but those limits
 * multiply once several repositories are scanned concurrently. Running every persist on this
 * bounded scheduler makes the DB-write concurrency ceiling absolute (default 10, see
 * github.limits.max-concurrent-db-writes) regardless of how the per-stage limits combine.
 */
@Configuration
@RequiredArgsConstructor
public class GithubPersistenceSchedulerConfig {

  private final GithubProperties properties;

  @Bean
  public Scheduler githubDbWriteScheduler() {
    return Schedulers.newBoundedElastic(
        properties.getLimits().getMaxConcurrentDbWrites(),
        Schedulers.DEFAULT_BOUNDED_ELASTIC_QUEUESIZE,
        "github-db-writer");
  }
}
