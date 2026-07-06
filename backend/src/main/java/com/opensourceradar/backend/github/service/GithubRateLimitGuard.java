package com.opensourceradar.backend.github.service;

import com.opensourceradar.backend.github.client.GithubRestClient;
import com.opensourceradar.backend.github.config.GithubProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

/** Lets schedulers check remaining GitHub quota before starting a batch scan. */
@Component
@Slf4j
@RequiredArgsConstructor
public class GithubRateLimitGuard {

  private final GithubRestClient githubRestClient;
  private final GithubProperties properties;

  public Mono<Boolean> hasSufficientQuota() {
    return githubRestClient
        .getRateLimit()
        .map(
            response ->
                response.resources().core().remaining()
                    >= properties.getRateLimit().getMinRemainingThreshold())
        .doOnNext(
            sufficient -> {
              if (!sufficient) {
                log.warn(
                    "GitHub rate limit below threshold ({}); skipping scheduled scan",
                    properties.getRateLimit().getMinRemainingThreshold());
              }
            })
        .onErrorReturn(false);
  }
}
