package com.opensourceradar.backend.github.service;

import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;

/**
 * Truncates a scan stream at a configured ceiling instead of letting an oversized repository (e.g.
 * a tutorial repo with tens of thousands of issues) exhaust memory, the DB pool, or the GitHub rate
 * limit. Requesting {@code limit + 1} items lets us detect truncation (and log a warning) while
 * still capping how far pagination runs — once the limit is reached, no further pages are fetched.
 */
@Slf4j
final class GithubScanLimiter {

  private GithubScanLimiter() {}

  static <T> Flux<T> capWithWarning(Flux<T> source, int limit, String description) {
    return source
        .take(limit + 1)
        .collectList()
        .flatMapMany(
            items -> {
              if (items.size() > limit) {
                log.warn(
                    "{} exceeded the configured limit of {} — truncating scan, partial data will"
                        + " be saved",
                    description,
                    limit);
                return Flux.fromIterable(items.subList(0, limit));
              }
              return Flux.fromIterable(items);
            });
  }
}
