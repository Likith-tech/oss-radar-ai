package com.opensourceradar.backend.dto.issue;

import com.opensourceradar.backend.enums.Difficulty;
import com.opensourceradar.backend.enums.IssueStatus;
import java.time.Instant;

public record IssueUpdateRequest(IssueStatus status, Difficulty difficulty, Instant closedAt) {}
