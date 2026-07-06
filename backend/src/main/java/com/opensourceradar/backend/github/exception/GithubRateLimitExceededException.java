package com.opensourceradar.backend.github.exception;

import com.opensourceradar.backend.exception.ApiException;
import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * GitHub's primary rate limit is exhausted; not retryable until {@link #getResetEpochSeconds()}.
 */
@Getter
public class GithubRateLimitExceededException extends ApiException {

  private final long resetEpochSeconds;

  public GithubRateLimitExceededException(long resetEpochSeconds) {
    super(
        HttpStatus.TOO_MANY_REQUESTS,
        "GitHub API rate limit exceeded, resets at epoch " + resetEpochSeconds);
    this.resetEpochSeconds = resetEpochSeconds;
  }
}
