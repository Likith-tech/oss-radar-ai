package com.opensourceradar.backend.repository;

import com.opensourceradar.backend.entity.RepositoryMetrics;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepositoryMetricsRepository extends JpaRepository<RepositoryMetrics, UUID> {

  Optional<RepositoryMetrics> findByRepositoryId(UUID repositoryId);
}
