package com.opensourceradar.backend.github.client;

import com.opensourceradar.backend.github.dto.GithubGraphQlResponse;
import com.opensourceradar.backend.github.dto.GithubRepositorySummaryDto;
import com.opensourceradar.backend.github.exception.GithubTransientException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

/**
 * Batches what would otherwise be several REST calls (stars, forks, open/closed issue and PR
 * counts, primary language, license, default branch) into one GraphQL request per repository.
 */
@Component
@Slf4j
public class GithubGraphQlClient {

  private static final String REPOSITORY_SUMMARY_QUERY =
      """
            query($owner: String!, $name: String!) {
              repository(owner: $owner, name: $name) {
                stargazerCount
                forkCount
                openIssues: issues(states: OPEN) { totalCount }
                closedIssues: issues(states: CLOSED) { totalCount }
                openPullRequests: pullRequests(states: OPEN) { totalCount }
                mergedPullRequests: pullRequests(states: MERGED) { totalCount }
                primaryLanguage { name }
                licenseInfo { name }
                defaultBranchRef { name }
              }
            }
            """;

  private static final ParameterizedTypeReference<GithubGraphQlResponse<GithubRepositorySummaryDto>>
      REPOSITORY_SUMMARY_TYPE = new ParameterizedTypeReference<>() {};

  private final WebClient webClient;

  public GithubGraphQlClient(@Qualifier("githubGraphQlWebClient") WebClient webClient) {
    this.webClient = webClient;
  }

  @Retry(name = "github")
  @RateLimiter(name = "github")
  @CircuitBreaker(name = "github", fallbackMethod = "fetchRepositorySummaryFallback")
  public Mono<GithubRepositorySummaryDto> fetchRepositorySummary(String owner, String name) {
    Map<String, Object> body =
        Map.of(
            "query", REPOSITORY_SUMMARY_QUERY, "variables", Map.of("owner", owner, "name", name));

    return webClient
        .post()
        .bodyValue(body)
        .exchangeToMono(
            response -> {
              if (response.statusCode().isError()) {
                return GithubErrorMapper.map(
                        response, "graphql repository summary " + owner + "/" + name)
                    .flatMap(Mono::error);
              }
              return response.bodyToMono(REPOSITORY_SUMMARY_TYPE);
            })
        .flatMap(
            response -> {
              if (response.hasErrors()) {
                return Mono.error(
                    new GithubTransientException(
                        "GitHub GraphQL error for "
                            + owner
                            + "/"
                            + name
                            + ": "
                            + response.errors()));
              }
              return Mono.just(response.data());
            });
  }

  @SuppressWarnings("unused")
  private Mono<GithubRepositorySummaryDto> fetchRepositorySummaryFallback(
      String owner, String name, Throwable t) {
    log.warn("GitHub GraphQL circuit open for {}/{}: {}", owner, name, t.getMessage());
    return Mono.error(
        new GithubTransientException("GitHub GraphQL API temporarily unavailable", t));
  }
}
