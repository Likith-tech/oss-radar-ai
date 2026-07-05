package com.opensourceradar.backend.repository;

import com.opensourceradar.backend.entity.Contribution;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContributionRepository extends JpaRepository<Contribution, UUID> {

  List<Contribution> findByUserId(UUID userId);

  List<Contribution> findByRepositoryId(UUID repositoryId);
}
