package com.opensourceradar.backend.repository;

import com.opensourceradar.backend.entity.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepositoryRepository extends JpaRepository<Repository, UUID> {

  Optional<Repository> findByFullName(String fullName);

  List<Repository> findByOrganizationId(UUID organizationId);

  Optional<Repository> findByGithubRepoId(Long githubRepoId);

  Page<Repository> findByArchivedFalse(Pageable pageable);
}
