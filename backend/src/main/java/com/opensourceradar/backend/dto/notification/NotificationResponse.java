package com.opensourceradar.backend.dto.notification;

import com.opensourceradar.backend.enums.NotificationType;
import java.time.Instant;
import java.util.UUID;

public record NotificationResponse(
    UUID id,
    NotificationType type,
    String title,
    String message,
    boolean read,
    Instant readAt,
    UUID relatedOpportunityId,
    Instant createdAt) {}
