package com.opensourceradar.backend.repository;

import com.opensourceradar.backend.entity.GithubAccount;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GithubAccountRepository extends JpaRepository<GithubAccount, UUID> {

  Optional<GithubAccount> findByUserId(UUID userId);

  Optional<GithubAccount> findByGithubId(Long githubId);
}
