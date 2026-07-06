package com.opensourceradar.backend.github.dto;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

/** Present on GithubIssueDto only when the "issue" is actually a pull request. */
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record GithubIssuePullRequestRef(String url) {}
