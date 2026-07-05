package com.opensourceradar.backend.dto.savedissue;

import com.opensourceradar.backend.dto.issue.IssueResponse;
import java.time.Instant;
import java.util.UUID;

public record SavedIssueResponse(UUID id, IssueResponse issue, String notes, Instant createdAt) {}
