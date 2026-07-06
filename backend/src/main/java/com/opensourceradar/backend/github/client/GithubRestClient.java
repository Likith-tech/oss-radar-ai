package com.opensourceradar.backend.github.client;

import com.opensourceradar.backend.github.dto.GithubCommitDto;
import com.opensourceradar.backend.github.dto.GithubContributorDto;
import com.opensourceradar.backend.github.dto.GithubIssueDto;
import com.opensourceradar.backend.github.dto.GithubOrganizationDto;
import com.opensourceradar.backend.github.dto.GithubPullRequestDto;
import com.opensourceradar.backend.github.dto.GithubRateLimitResponse;
import com.opensourceradar.backend.github.dto.GithubReleaseDto;
import com.opensourceradar.backend.github.dto.GithubRepoDto;
import com.opensourceradar.backend.github.dto.GithubReviewDto;
import com.opensourceradar.backend.github.exception.GithubTransientException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import java.net.URI;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Thin, honest wrapper around the GitHub REST API: no business filtering here (e.g. issue vs.
 * pull-request separation is the scanner services' job), just typed requests, pagination, error
 * mapping, and resilience.
 */
@Component
@Slf4j
public class GithubRestClient {

  private static final int PER_PAGE = 100;

  private final WebClient webClient;

  public GithubRestClient(@Qualifier("githubRestWebClient") WebClient webClient) {
    this.webClient = webClient;
  }

  @Retry(name = "github")
  @RateLimiter(name = "github")
  @CircuitBreaker(name = "github", fallbackMethod = "singleFallback")
  public Mono<GithubRepoDto> getRepository(String owner, String repo) {
    String context = "repository " + owner + "/" + repo;
    return webClient
        .get()
        .uri("/repos/{owner}/{repo}", owner, repo)
        .exchangeToMono(
            response ->
                response.statusCode().isError()
                    ? GithubErrorMapper.map(response, context).flatMap(Mono::error)
                    : response.bodyToMono(GithubRepoDto.class));
  }

  @Retry(name = "github")
  @RateLimiter(name = "github")
  @CircuitBreaker(name = "github", fallbackMethod = "conditionalFallback")
  public Mono<GithubConditionalResult<GithubRepoDto>> getRepositoryConditional(
      String owner, String repo, String previousETag) {
    String context = "repository " + owner + "/" + repo;
    WebClient.RequestHeadersSpec<?> request =
        webClient.get().uri("/repos/{owner}/{repo}", owner, repo);
    if (previousETag != null && !previousETag.isBlank()) {
      request = request.header(HttpHeaders.IF_NONE_MATCH, previousETag);
    }
    return request.exchangeToMono(
        response -> {
          if (response.statusCode().value() == 304) {
            return Mono.just(GithubConditionalResult.<GithubRepoDto>unmodified());
          }
          if (response.statusCode().isError()) {
            return GithubErrorMapper.map(response, context).flatMap(Mono::error);
          }
          String etag = response.headers().asHttpHeaders().getFirst(HttpHeaders.ETAG);
          return response
              .bodyToMono(GithubRepoDto.class)
              .map(dto -> GithubConditionalResult.of(dto, etag));
        });
  }

  @Retry(name = "github")
  @RateLimiter(name = "github")
  @CircuitBreaker(name = "github", fallbackMethod = "singleFallback")
  public Mono<GithubOrganizationDto> getOrganization(String org) {
    String context = "organization " + org;
    return webClient
        .get()
        .uri("/orgs/{org}", org)
        .exchangeToMono(
            response ->
                response.statusCode().isError()
                    ? GithubErrorMapper.map(response, context).flatMap(Mono::error)
                    : response.bodyToMono(GithubOrganizationDto.class));
  }

  @Retry(name = "github")
  @CircuitBreaker(name = "github", fallbackMethod = "singleFallback")
  public Mono<GithubRateLimitResponse> getRateLimit() {
    String context = "rate_limit";
    return webClient
        .get()
        .uri("/rate_limit")
        .exchangeToMono(
            response ->
                response.statusCode().isError()
                    ? GithubErrorMapper.map(response, context).flatMap(Mono::error)
                    : response.bodyToMono(GithubRateLimitResponse.class));
  }

  @Retry(name = "github")
  @RateLimiter(name = "github")
  @CircuitBreaker(name = "github", fallbackMethod = "collectionFallback")
  public Flux<GithubRepoDto> listOrganizationRepositories(String org) {
    return fetchAllPages(
        "/orgs/{org}/repos?per_page={perPage}",
        GithubRepoDto[].class,
        "org repos " + org,
        org,
        PER_PAGE);
  }

  @Retry(name = "github")
  @RateLimiter(name = "github")
  @CircuitBreaker(name = "github", fallbackMethod = "collectionFallback")
  public Flux<GithubRepoDto> listUserRepositories(String username) {
    return fetchAllPages(
        "/users/{username}/repos?per_page={perPage}",
        GithubRepoDto[].class,
        "user repos " + username,
        username,
        PER_PAGE);
  }

  @Retry(name = "github")
  @RateLimiter(name = "github")
  @CircuitBreaker(name = "github", fallbackMethod = "collectionFallback")
  public Flux<GithubIssueDto> listAllIssues(String owner, String repo) {
    return fetchAllPages(
        "/repos/{owner}/{repo}/issues?state=all&per_page={perPage}",
        GithubIssueDto[].class,
        "issues " + owner + "/" + repo,
        owner,
        repo,
        PER_PAGE);
  }

  @Retry(name = "github")
  @RateLimiter(name = "github")
  @CircuitBreaker(name = "github", fallbackMethod = "collectionFallback")
  public Flux<GithubPullRequestDto> listAllPullRequests(String owner, String repo) {
    return fetchAllPages(
        "/repos/{owner}/{repo}/pulls?state=all&per_page={perPage}",
        GithubPullRequestDto[].class,
        "pulls " + owner + "/" + repo,
        owner,
        repo,
        PER_PAGE);
  }

  @Retry(name = "github")
  @RateLimiter(name = "github")
  @CircuitBreaker(name = "github", fallbackMethod = "collectionFallback")
  public Flux<GithubReviewDto> listReviews(String owner, String repo, int pullRequestNumber) {
    return fetchAllPages(
        "/repos/{owner}/{repo}/pulls/{number}/reviews?per_page={perPage}",
        GithubReviewDto[].class,
        "reviews " + owner + "/" + repo + "#" + pullRequestNumber,
        owner,
        repo,
        pullRequestNumber,
        PER_PAGE);
  }

  @Retry(name = "github")
  @RateLimiter(name = "github")
  @CircuitBreaker(name = "github", fallbackMethod = "collectionFallback")
  public Flux<GithubContributorDto> listContributors(String owner, String repo) {
    return fetchAllPages(
        "/repos/{owner}/{repo}/contributors?per_page={perPage}",
        GithubContributorDto[].class,
        "contributors " + owner + "/" + repo,
        owner,
        repo,
        PER_PAGE);
  }

  @Retry(name = "github")
  @RateLimiter(name = "github")
  @CircuitBreaker(name = "github", fallbackMethod = "collectionFallback")
  public Flux<GithubReleaseDto> listReleases(String owner, String repo) {
    return fetchAllPages(
        "/repos/{owner}/{repo}/releases?per_page={perPage}",
        GithubReleaseDto[].class,
        "releases " + owner + "/" + repo,
        owner,
        repo,
        PER_PAGE);
  }

  @Retry(name = "github")
  @RateLimiter(name = "github")
  @CircuitBreaker(name = "github", fallbackMethod = "collectionFallback")
  public Flux<GithubCommitDto> listCommits(String owner, String repo) {
    return fetchAllPages(
        "/repos/{owner}/{repo}/commits?per_page={perPage}",
        GithubCommitDto[].class,
        "commits " + owner + "/" + repo,
        owner,
        repo,
        PER_PAGE);
  }

  private <T> Flux<T> fetchAllPages(
      String uriTemplate, Class<T[]> arrayType, String context, Object... uriVars) {
    return exchangePage(webClient.get().uri(uriTemplate, uriVars), arrayType, context)
        .expand(
            page ->
                page.nextUrl() == null
                    ? Mono.empty()
                    : exchangePage(
                        webClient.get().uri(URI.create(page.nextUrl())), arrayType, context))
        .flatMapIterable(GithubPage::items);
  }

  private <T> Mono<GithubPage<T>> exchangePage(
      WebClient.RequestHeadersSpec<?> request, Class<T[]> arrayType, String context) {
    return request.exchangeToMono(
        response -> {
          if (response.statusCode().isError()) {
            return GithubErrorMapper.map(response, context).flatMap(Mono::error);
          }
          String nextUrl =
              GithubLinkHeaderParser.parseNextLink(
                      response.headers().asHttpHeaders().getFirst(HttpHeaders.LINK))
                  .orElse(null);
          return response
              .bodyToMono(arrayType)
              .map(arr -> new GithubPage<>(java.util.List.of(arr), nextUrl));
        });
  }

  @SuppressWarnings("unused")
  private <T> Mono<T> singleFallback(String owner, String repo, Throwable t) {
    log.warn("GitHub circuit open, failing fast for {}/{}: {}", owner, repo, t.getMessage());
    return Mono.error(new GithubTransientException("GitHub API temporarily unavailable", t));
  }

  @SuppressWarnings("unused")
  private <T> Mono<T> singleFallback(String org, Throwable t) {
    log.warn("GitHub circuit open, failing fast for {}: {}", org, t.getMessage());
    return Mono.error(new GithubTransientException("GitHub API temporarily unavailable", t));
  }

  @SuppressWarnings("unused")
  private <T> Mono<T> singleFallback(Throwable t) {
    log.warn("GitHub circuit open, failing fast: {}", t.getMessage());
    return Mono.error(new GithubTransientException("GitHub API temporarily unavailable", t));
  }

  @SuppressWarnings("unused")
  private <T> Mono<GithubConditionalResult<T>> conditionalFallback(
      String owner, String repo, String previousETag, Throwable t) {
    log.warn("GitHub circuit open, failing fast for {}/{}: {}", owner, repo, t.getMessage());
    return Mono.error(new GithubTransientException("GitHub API temporarily unavailable", t));
  }

  @SuppressWarnings("unused")
  private <T> Flux<T> collectionFallback(String owner, String repo, Throwable t) {
    log.warn("GitHub circuit open, failing fast for {}/{}: {}", owner, repo, t.getMessage());
    return Flux.error(new GithubTransientException("GitHub API temporarily unavailable", t));
  }

  @SuppressWarnings("unused")
  private <T> Flux<T> collectionFallback(String org, Throwable t) {
    log.warn("GitHub circuit open, failing fast for {}: {}", org, t.getMessage());
    return Flux.error(new GithubTransientException("GitHub API temporarily unavailable", t));
  }

  @SuppressWarnings("unused")
  private <T> Flux<T> collectionFallback(
      String owner, String repo, int pullRequestNumber, Throwable t) {
    log.warn(
        "GitHub circuit open, failing fast for {}/{}#{}: {}",
        owner,
        repo,
        pullRequestNumber,
        t.getMessage());
    return Flux.error(new GithubTransientException("GitHub API temporarily unavailable", t));
  }
}
