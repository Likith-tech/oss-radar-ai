package com.opensourceradar.backend.repository;

import com.opensourceradar.backend.entity.PullRequest;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PullRequestRepository extends JpaRepository<PullRequest, UUID> {

  List<PullRequest> findByRepositoryId(UUID repositoryId);

  Optional<PullRequest> findByGithubPullRequestId(Long githubPullRequestId);

  Optional<PullRequest> findByRepositoryIdAndNumber(UUID repositoryId, int number);
}
