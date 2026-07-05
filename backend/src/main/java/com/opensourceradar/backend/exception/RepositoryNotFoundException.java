package com.opensourceradar.backend.exception;

import java.util.UUID;

public class RepositoryNotFoundException extends ResourceNotFoundException {

  public RepositoryNotFoundException(UUID id) {
    super("Repository not found: " + id);
  }
}
