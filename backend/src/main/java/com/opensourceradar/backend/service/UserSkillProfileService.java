package com.opensourceradar.backend.service;

import com.opensourceradar.backend.dto.userskillprofile.UserSkillProfileRequest;
import com.opensourceradar.backend.dto.userskillprofile.UserSkillProfileResponse;
import java.util.UUID;

public interface UserSkillProfileService {

  UserSkillProfileResponse getProfile(UUID userId);

  UserSkillProfileResponse upsertProfile(UUID userId, UserSkillProfileRequest request);
}
