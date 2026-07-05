package com.opensourceradar.backend.exception;

import org.springframework.http.HttpStatus;

/** Thrown when a call to the GitHub API fails (rate limit, network error, unexpected response). */
public class GithubApiException extends ApiException {

  public GithubApiException(String message) {
    super(HttpStatus.BAD_GATEWAY, message);
  }

  public GithubApiException(String message, Throwable cause) {
    super(HttpStatus.BAD_GATEWAY, message);
    initCause(cause);
  }
}
