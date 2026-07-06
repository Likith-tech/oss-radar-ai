package com.opensourceradar.backend.github.dto;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import java.time.Instant;
import java.util.List;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record GithubRepoDto(
    Long id,
    String name,
    String fullName,
    GithubOwnerDto owner,
    String htmlUrl,
    String description,
    String defaultBranch,
    String visibility,
    boolean archived,
    boolean disabled,
    boolean fork,
    int stargazersCount,
    int forksCount,
    int watchersCount,
    int openIssuesCount,
    int subscribersCount,
    String language,
    List<String> topics,
    GithubLicenseDto license,
    Instant pushedAt,
    Instant createdAt,
    Instant updatedAt) {}
