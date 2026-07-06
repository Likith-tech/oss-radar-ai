package com.opensourceradar.backend.github.dto;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import java.time.Instant;
import java.util.List;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record GithubPullRequestDto(
    Long id,
    int number,
    String title,
    String body,
    String state,
    boolean draft,
    boolean merged,
    Instant mergedAt,
    String htmlUrl,
    GithubUserDto user,
    List<GithubUserDto> requestedReviewers,
    int comments,
    int reviewComments,
    int commits,
    int additions,
    int deletions,
    int changedFiles,
    Instant createdAt,
    Instant updatedAt,
    Instant closedAt,
    Boolean mergeable,
    String mergeableState) {}
