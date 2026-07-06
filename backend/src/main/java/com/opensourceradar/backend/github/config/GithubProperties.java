package com.opensourceradar.backend.github.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * {@code token} is intentionally not required: an absent token still allows unauthenticated GitHub
 * API access at a much lower rate limit, which is a valid (if degraded) mode of operation rather
 * than a startup-time failure.
 */
@Validated
@Getter
@Setter
@ConfigurationProperties(prefix = "github")
public class GithubProperties {

  @NotBlank private String baseUrl = "https://api.github.com";

  @NotBlank private String graphqlUrl = "https://api.github.com/graphql";

  private String token;

  @NotBlank private String userAgent = "OpenSourceRadarAI/1.0";

  @Positive private int connectTimeoutMillis = 5000;

  @Positive private int readTimeoutMillis = 10000;

  private RateLimit rateLimit = new RateLimit();

  private Limits limits = new Limits();

  @Getter
  @Setter
  public static class RateLimit {

    /**
     * Below this many remaining requests, schedulers skip their run rather than exhaust the quota.
     */
    @Positive private int minRemainingThreshold = 50;
  }

  /**
   * Hard ceilings that keep a single oversized repository (e.g. tutorial repos with tens of
   * thousands of issues) from exhausting memory, the DB connection pool, or the GitHub rate limit.
   * Scans are truncated, not rejected, once a limit is hit — partial data is still saved.
   */
  @Getter
  @Setter
  public static class Limits {

    /** Sent as GitHub's {@code per_page} query parameter on every paginated request. */
    @Positive private int pageSize = 50;

    @Positive private int maxIssuesPerRepo = 100;

    @Positive private int maxPullRequestsPerRepo = 50;

    @Positive private int maxRepositoriesPerDiscovery = 20;

    /** Hard cap on concurrent blocking DB writes across all GitHub scan activity. */
    @Positive private int maxConcurrentDbWrites = 10;
  }
}
