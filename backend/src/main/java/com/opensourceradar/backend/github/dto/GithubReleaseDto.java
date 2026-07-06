package com.opensourceradar.backend.github.dto;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import java.time.Instant;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record GithubReleaseDto(
    Long id,
    String tagName,
    String name,
    boolean draft,
    boolean prerelease,
    Instant publishedAt,
    String htmlUrl) {}
