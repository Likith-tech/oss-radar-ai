package com.opensourceradar.backend.dto.health;

public record GithubHealthResponse(
    String status, int remaining, int limit, long resetEpochSeconds) {}
