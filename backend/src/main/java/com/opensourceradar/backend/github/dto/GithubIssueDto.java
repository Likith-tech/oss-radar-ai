package com.opensourceradar.backend.github.dto;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import java.time.Instant;
import java.util.List;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record GithubIssueDto(
    Long id,
    int number,
    String title,
    String body,
    String state,
    String htmlUrl,
    GithubUserDto user,
    List<GithubLabelDto> labels,
    int comments,
    Instant createdAt,
    Instant updatedAt,
    Instant closedAt,
    GithubIssuePullRequestRef pullRequest) {

  public boolean isPullRequest() {
    return pullRequest != null;
  }
}
