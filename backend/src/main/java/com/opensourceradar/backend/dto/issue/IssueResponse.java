package com.opensourceradar.backend.dto.issue;

import com.opensourceradar.backend.dto.label.LabelResponse;
import com.opensourceradar.backend.dto.repository.RepositoryResponse;
import com.opensourceradar.backend.enums.Difficulty;
import com.opensourceradar.backend.enums.IssueStatus;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record IssueResponse(
    UUID id,
    int number,
    String title,
    String body,
    String url,
    String htmlUrl,
    IssueStatus status,
    Difficulty difficulty,
    Instant closedAt,
    RepositoryResponse repository,
    Set<LabelResponse> labels) {}
