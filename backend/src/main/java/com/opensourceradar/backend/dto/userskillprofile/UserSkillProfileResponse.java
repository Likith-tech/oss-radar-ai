package com.opensourceradar.backend.dto.userskillprofile;

import com.opensourceradar.backend.enums.Difficulty;
import java.util.List;
import java.util.UUID;

public record UserSkillProfileResponse(
    UUID id,
    UUID userId,
    List<String> languages,
    List<String> interestTags,
    Difficulty difficultyPreference) {}
