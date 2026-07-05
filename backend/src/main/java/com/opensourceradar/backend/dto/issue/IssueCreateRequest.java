package com.opensourceradar.backend.dto.issue;

import com.opensourceradar.backend.enums.Difficulty;
import com.opensourceradar.backend.enums.IssueStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record IssueCreateRequest(
    @NotNull UUID repositoryId,
    int number,
    @NotBlank String title,
    String body,
    String url,
    String htmlUrl,
    @NotNull IssueStatus status,
    Difficulty difficulty,
    Long githubIssueId) {}
