package com.opensourceradar.backend.dto.bounty;

import com.opensourceradar.backend.enums.BountyStatus;
import java.time.Instant;
import java.util.UUID;

public record BountyUpdateRequest(BountyStatus status, UUID claimedByUserId, Instant expiresAt) {}
