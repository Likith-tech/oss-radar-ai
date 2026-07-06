package com.opensourceradar.backend.controller;

import com.opensourceradar.backend.common.ApiResponse;
import com.opensourceradar.backend.common.AppConstants;
import com.opensourceradar.backend.dto.user.UserCreateRequest;
import com.opensourceradar.backend.dto.user.UserResponse;
import com.opensourceradar.backend.dto.user.UserUpdateRequest;
import com.opensourceradar.backend.service.UserService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(AppConstants.API_BASE_PATH + "/users")
@RequiredArgsConstructor
public class UserController {

  private final UserService userService;

  @PostMapping
  public ResponseEntity<ApiResponse<UserResponse>> createUser(
      @Valid @RequestBody UserCreateRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(ApiResponse.ok(userService.createUser(request)));
  }

  @GetMapping("/{id}")
  public ApiResponse<UserResponse> getUser(@PathVariable UUID id) {
    return ApiResponse.ok(userService.getUser(id));
  }

  @GetMapping
  public ApiResponse<List<UserResponse>> getAllUsers() {
    return ApiResponse.ok(userService.getAllUsers());
  }

  @PutMapping("/{id}")
  public ApiResponse<UserResponse> updateUser(
      @PathVariable UUID id, @Valid @RequestBody UserUpdateRequest request) {
    return ApiResponse.ok(userService.updateUser(id, request));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteUser(@PathVariable UUID id) {
    userService.deleteUser(id);
    return ResponseEntity.noContent().build();
  }
}
