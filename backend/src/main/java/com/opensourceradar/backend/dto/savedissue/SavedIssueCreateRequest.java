package com.opensourceradar.backend.dto.savedissue;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record SavedIssueCreateRequest(@NotNull UUID issueId, String notes) {}
