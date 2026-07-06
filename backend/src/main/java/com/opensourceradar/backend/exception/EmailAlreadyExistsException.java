package com.opensourceradar.backend.exception;

import org.springframework.http.HttpStatus;

public class EmailAlreadyExistsException extends ApiException {

  public EmailAlreadyExistsException(String email) {
    super(HttpStatus.CONFLICT, "An account already exists for email: " + email);
  }
}
