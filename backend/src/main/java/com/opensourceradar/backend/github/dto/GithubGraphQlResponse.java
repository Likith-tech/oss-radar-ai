package com.opensourceradar.backend.github.dto;

import java.util.List;

public record GithubGraphQlResponse<T>(T data, List<GithubGraphQlError> errors) {

  public record GithubGraphQlError(String message) {}

  public boolean hasErrors() {
    return errors != null && !errors.isEmpty();
  }
}
