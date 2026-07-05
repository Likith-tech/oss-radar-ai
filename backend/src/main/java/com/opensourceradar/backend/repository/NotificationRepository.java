package com.opensourceradar.backend.repository;

import com.opensourceradar.backend.entity.Notification;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, UUID> {

  List<Notification> findByUserId(UUID userId);

  List<Notification> findByUserIdAndReadFalse(UUID userId);
}
