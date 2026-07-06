package com.opensourceradar.backend.github.dto;

/** Result of the batched GraphQL repository-summary query (see GithubGraphQlClient). */
public record GithubRepositorySummaryDto(RepositoryData repository) {

  public record RepositoryData(
      int stargazerCount,
      int forkCount,
      CountField openIssues,
      CountField closedIssues,
      CountField openPullRequests,
      CountField mergedPullRequests,
      LanguageField primaryLanguage,
      LicenseField licenseInfo,
      BranchField defaultBranchRef) {}

  public record CountField(int totalCount) {}

  public record LanguageField(String name) {}

  public record LicenseField(String name) {}

  public record BranchField(String name) {}
}
