package com.opensourceradar.backend.controller;

import com.opensourceradar.backend.common.ApiResponse;
import com.opensourceradar.backend.common.AppConstants;
import com.opensourceradar.backend.dto.userskillprofile.UserSkillProfileRequest;
import com.opensourceradar.backend.dto.userskillprofile.UserSkillProfileResponse;
import com.opensourceradar.backend.service.UserSkillProfileService;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Feeds the recommendation engine's languageMatch/difficultyMatch scoring factors. */
@RestController
@RequestMapping(AppConstants.API_BASE_PATH + "/users/{userId}/skill-profile")
@RequiredArgsConstructor
public class UserSkillProfileController {

  private final UserSkillProfileService userSkillProfileService;

  @GetMapping
  public ApiResponse<UserSkillProfileResponse> getProfile(@PathVariable UUID userId) {
    return ApiResponse.ok(userSkillProfileService.getProfile(userId));
  }

  @PutMapping
  public ApiResponse<UserSkillProfileResponse> upsertProfile(
      @PathVariable UUID userId, @Valid @RequestBody UserSkillProfileRequest request) {
    return ApiResponse.ok(userSkillProfileService.upsertProfile(userId, request));
  }
}
