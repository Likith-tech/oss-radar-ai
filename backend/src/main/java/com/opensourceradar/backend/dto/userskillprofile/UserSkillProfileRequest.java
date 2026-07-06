package com.opensourceradar.backend.dto.userskillprofile;

import com.opensourceradar.backend.enums.Difficulty;
import java.util.List;

public record UserSkillProfileRequest(
    List<String> languages, List<String> interestTags, Difficulty difficultyPreference) {}
