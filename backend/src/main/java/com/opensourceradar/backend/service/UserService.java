package com.opensourceradar.backend.service;

import com.opensourceradar.backend.dto.user.UserCreateRequest;
import com.opensourceradar.backend.dto.user.UserResponse;
import com.opensourceradar.backend.dto.user.UserUpdateRequest;
import java.util.List;
import java.util.UUID;

public interface UserService {

  UserResponse createUser(UserCreateRequest request);

  UserResponse updateUser(UUID id, UserUpdateRequest request);

  UserResponse getUser(UUID id);

  List<UserResponse> getAllUsers();

  void deleteUser(UUID id);
}
