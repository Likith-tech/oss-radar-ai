package com.opensourceradar.backend.mapper;

import com.opensourceradar.backend.dto.user.UserCreateRequest;
import com.opensourceradar.backend.dto.user.UserResponse;
import com.opensourceradar.backend.dto.user.UserUpdateRequest;
import com.opensourceradar.backend.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface UserMapper {

  @Mapping(target = "passwordHash", ignore = true)
  User toEntity(UserCreateRequest request);

  UserResponse toResponse(User user);

  void updateEntityFromDto(UserUpdateRequest request, @MappingTarget User user);
}
