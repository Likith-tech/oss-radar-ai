package com.opensourceradar.backend.dto.contribution;

import com.opensourceradar.backend.enums.IssueStatus;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record ContributionCreateRequest(
    @NotNull UUID repositoryId, UUID issueId, @NotNull IssueStatus status) {}
