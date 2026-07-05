package com.opensourceradar.backend.exception;

import java.util.UUID;

public class IssueNotFoundException extends ResourceNotFoundException {

  public IssueNotFoundException(UUID id) {
    super("Issue not found: " + id);
  }
}
