package com.opensourceradar.backend.dto.opportunity;

import com.opensourceradar.backend.enums.Difficulty;
import java.time.Instant;

public record OpportunityUpdateRequest(
    String title, String description, Difficulty difficulty, Instant expiresAt) {}
