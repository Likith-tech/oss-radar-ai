package com.opensourceradar.backend.service;

import com.opensourceradar.backend.dto.userskillprofile.UserSkillProfileRequest;
import com.opensourceradar.backend.dto.userskillprofile.UserSkillProfileResponse;
import com.opensourceradar.backend.entity.Language;
import com.opensourceradar.backend.entity.User;
import com.opensourceradar.backend.entity.UserSkillProfile;
import com.opensourceradar.backend.exception.ResourceNotFoundException;
import com.opensourceradar.backend.exception.UserNotFoundException;
import com.opensourceradar.backend.mapper.UserSkillProfileMapper;
import com.opensourceradar.backend.repository.LanguageRepository;
import com.opensourceradar.backend.repository.UserRepository;
import com.opensourceradar.backend.repository.UserSkillProfileRepository;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class UserSkillProfileServiceImpl implements UserSkillProfileService {

  private final UserSkillProfileRepository userSkillProfileRepository;
  private final UserRepository userRepository;
  private final LanguageRepository languageRepository;
  private final UserSkillProfileMapper userSkillProfileMapper;

  @Override
  @Transactional(readOnly = true)
  public UserSkillProfileResponse getProfile(UUID userId) {
    return userSkillProfileMapper.toResponse(
        userSkillProfileRepository
            .findByUserId(userId)
            .orElseThrow(
                () ->
                    new ResourceNotFoundException("Skill profile not found for user: " + userId)));
  }

  @Override
  public UserSkillProfileResponse upsertProfile(UUID userId, UserSkillProfileRequest request) {
    UserSkillProfile profile =
        userSkillProfileRepository
            .findByUserId(userId)
            .orElseGet(
                () -> {
                  User user =
                      userRepository
                          .findById(userId)
                          .orElseThrow(() -> new UserNotFoundException(userId));
                  return UserSkillProfile.builder().user(user).build();
                });

    profile.setLanguages(resolveLanguages(request.languages()));
    profile.setInterestTags(request.interestTags() == null ? List.of() : request.interestTags());
    profile.setDifficultyPreference(request.difficultyPreference());

    return userSkillProfileMapper.toResponse(userSkillProfileRepository.save(profile));
  }

  private Set<Language> resolveLanguages(List<String> languageNames) {
    if (languageNames == null || languageNames.isEmpty()) {
      return Set.of();
    }
    return languageNames.stream()
        .map(
            name ->
                languageRepository
                    .findByName(name)
                    .orElseGet(
                        () -> languageRepository.save(Language.builder().name(name).build())))
        .collect(Collectors.toSet());
  }
}
