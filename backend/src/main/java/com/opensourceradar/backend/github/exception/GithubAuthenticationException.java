package com.opensourceradar.backend.github.exception;

import com.opensourceradar.backend.exception.ApiException;
import org.springframework.http.HttpStatus;

/** The configured GitHub token is missing, invalid, or expired (401 response). */
public class GithubAuthenticationException extends ApiException {

  public GithubAuthenticationException(String message) {
    super(HttpStatus.UNAUTHORIZED, message);
  }
}
