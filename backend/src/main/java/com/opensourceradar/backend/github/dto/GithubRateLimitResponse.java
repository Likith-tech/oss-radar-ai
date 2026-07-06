package com.opensourceradar.backend.github.dto;

public record GithubRateLimitResponse(GithubRateLimitResources resources) {

  public record GithubRateLimitResources(
      GithubRateLimitDetail core, GithubRateLimitDetail graphql) {}

  public record GithubRateLimitDetail(int limit, int remaining, long reset, int used) {}
}
