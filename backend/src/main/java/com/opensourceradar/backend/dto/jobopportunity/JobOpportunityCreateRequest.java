package com.opensourceradar.backend.dto.jobopportunity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.UUID;

public record JobOpportunityCreateRequest(
    @NotNull UUID companyId,
    @NotBlank String title,
    String description,
    String url,
    String location,
    boolean remote,
    String employmentType,
    Instant postedAt,
    Instant expiresAt) {}
