package com.opensourceradar.backend.github.dto;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record GithubOrganizationDto(
    Long id,
    String login,
    String avatarUrl,
    String htmlUrl,
    String description,
    String name,
    int publicRepos) {}
