package com.opensourceradar.backend.github.exception;

import com.opensourceradar.backend.exception.GithubApiException;

/** Retryable GitHub API failures (5xx, network errors, secondary rate limiting). */
public class GithubTransientException extends GithubApiException {

  public GithubTransientException(String message) {
    super(message);
  }

  public GithubTransientException(String message, Throwable cause) {
    super(message, cause);
  }
}
