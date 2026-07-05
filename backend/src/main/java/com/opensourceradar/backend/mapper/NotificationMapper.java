package com.opensourceradar.backend.mapper;

import com.opensourceradar.backend.dto.notification.NotificationResponse;
import com.opensourceradar.backend.entity.Notification;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface NotificationMapper {

  @Mapping(source = "relatedOpportunity.id", target = "relatedOpportunityId")
  NotificationResponse toResponse(Notification notification);
}
