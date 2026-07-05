package com.opensourceradar.backend.dto.bounty;

import com.opensourceradar.backend.dto.source.SourceResponse;
import com.opensourceradar.backend.enums.BountyStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record BountyResponse(
    UUID id,
    BigDecimal amount,
    String currency,
    BountyStatus status,
    String url,
    Instant postedAt,
    Instant expiresAt,
    UUID issueId,
    SourceResponse source) {}
