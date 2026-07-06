package com.opensourceradar.backend.github.client;

import com.opensourceradar.backend.exception.GithubApiException;
import com.opensourceradar.backend.github.exception.GithubAuthenticationException;
import com.opensourceradar.backend.github.exception.GithubNotFoundException;
import com.opensourceradar.backend.github.exception.GithubRateLimitExceededException;
import com.opensourceradar.backend.github.exception.GithubTransientException;
import java.time.Instant;
import org.springframework.http.HttpHeaders;
import org.springframework.web.reactive.function.client.ClientResponse;
import reactor.core.publisher.Mono;

/** Translates GitHub REST API error responses into typed exceptions callers can react to. */
final class GithubErrorMapper {

  private GithubErrorMapper() {}

  static Mono<? extends Throwable> map(ClientResponse response, String context) {
    int status = response.statusCode().value();
    HttpHeaders headers = response.headers().asHttpHeaders();

    if (status == 401) {
      return Mono.just(
          new GithubAuthenticationException("GitHub authentication failed for " + context));
    }
    if (status == 404) {
      return Mono.just(new GithubNotFoundException("GitHub resource not found: " + context));
    }
    if (status == 403) {
      if ("0".equals(headers.getFirst("X-RateLimit-Remaining"))) {
        return Mono.just(new GithubRateLimitExceededException(parseResetEpoch(headers)));
      }
      return Mono.just(
          new GithubTransientException("GitHub secondary rate limit or forbidden for " + context));
    }
    if (status >= 500) {
      return Mono.just(
          new GithubTransientException("GitHub server error (" + status + ") for " + context));
    }
    return Mono.just(new GithubApiException("GitHub API error (" + status + ") for " + context));
  }

  private static long parseResetEpoch(HttpHeaders headers) {
    String reset = headers.getFirst("X-RateLimit-Reset");
    if (reset == null) {
      return Instant.now().plusSeconds(60).getEpochSecond();
    }
    try {
      return Long.parseLong(reset);
    } catch (NumberFormatException e) {
      return Instant.now().plusSeconds(60).getEpochSecond();
    }
  }
}
