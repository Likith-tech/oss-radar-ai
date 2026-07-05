package com.opensourceradar.backend.repository;

import com.opensourceradar.backend.entity.Source;
import com.opensourceradar.backend.enums.RepositorySource;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SourceRepository extends JpaRepository<Source, UUID> {

  Optional<Source> findByName(String name);

  List<Source> findByType(RepositorySource type);
}
