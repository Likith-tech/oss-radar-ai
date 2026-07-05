package com.opensourceradar.backend.dto.jobopportunity;

import com.opensourceradar.backend.dto.company.CompanyResponse;
import java.time.Instant;
import java.util.UUID;

public record JobOpportunityResponse(
    UUID id,
    String title,
    String description,
    String url,
    String location,
    boolean remote,
    String employmentType,
    Instant postedAt,
    Instant expiresAt,
    CompanyResponse company) {}
