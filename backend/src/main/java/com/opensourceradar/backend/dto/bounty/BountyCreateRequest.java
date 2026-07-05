package com.opensourceradar.backend.dto.bounty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record BountyCreateRequest(
    UUID issueId,
    @NotNull UUID sourceId,
    @NotNull @Positive BigDecimal amount,
    @NotBlank String currency,
    String url,
    Instant postedAt,
    Instant expiresAt) {}
