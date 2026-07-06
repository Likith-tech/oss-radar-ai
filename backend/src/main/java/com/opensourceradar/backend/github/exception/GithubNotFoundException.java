package com.opensourceradar.backend.github.exception;

import com.opensourceradar.backend.exception.ResourceNotFoundException;

/** The requested resource does not exist on GitHub (404 response). */
public class GithubNotFoundException extends ResourceNotFoundException {

  public GithubNotFoundException(String message) {
    super(message);
  }
}
