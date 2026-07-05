package com.opensourceradar.backend.repository;

import com.opensourceradar.backend.entity.Language;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LanguageRepository extends JpaRepository<Language, UUID> {

  Optional<Language> findByName(String name);
}
