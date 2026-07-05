package com.opensourceradar.backend.service;

import com.opensourceradar.backend.dto.notification.NotificationResponse;
import com.opensourceradar.backend.dto.notification.NotificationUpdateRequest;
import java.util.List;
import java.util.UUID;

public interface NotificationService {

  List<NotificationResponse> getNotificationsForUser(UUID userId);

  NotificationResponse markAsRead(UUID notificationId, NotificationUpdateRequest request);
}
