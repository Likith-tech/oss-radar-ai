package com.opensourceradar.backend.exception;

import java.util.UUID;

public class BountyNotFoundException extends ResourceNotFoundException {

  public BountyNotFoundException(UUID id) {
    super("Bounty not found: " + id);
  }
}
