package com.opensourceradar.backend.exception;

import java.util.UUID;

public class OpportunityNotFoundException extends ResourceNotFoundException {

  public OpportunityNotFoundException(UUID id) {
    super("Opportunity not found: " + id);
  }
}
