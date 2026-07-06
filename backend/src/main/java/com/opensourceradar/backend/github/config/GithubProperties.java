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

  @Getter
  @Setter
  public static class RateLimit {

    /**
     * Below this many remaining requests, schedulers skip their run rather than exhaust the quota.
     */
    @Positive private int minRemainingThreshold = 50;
  }
}
