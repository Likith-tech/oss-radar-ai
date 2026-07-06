package com.opensourceradar.backend.repository;

import com.opensourceradar.backend.entity.UserSkillProfile;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserSkillProfileRepository extends JpaRepository<UserSkillProfile, UUID> {

  Optional<UserSkillProfile> findByUserId(UUID userId);
}
