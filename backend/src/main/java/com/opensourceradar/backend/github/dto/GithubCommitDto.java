package com.opensourceradar.backend.github.dto;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import java.time.Instant;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record GithubCommitDto(String sha, GithubCommitDetail commit) {

  @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
  public record GithubCommitDetail(GithubCommitAuthor author, String message) {}

  @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
  public record GithubCommitAuthor(String name, Instant date) {}
}
