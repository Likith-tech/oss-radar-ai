package com.opensourceradar.backend.dto.jobopportunity;

import java.time.Instant;

public record JobOpportunityUpdateRequest(
    String description, String location, Boolean remote, Instant expiresAt) {}
