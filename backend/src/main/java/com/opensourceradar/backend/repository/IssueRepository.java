package com.opensourceradar.backend.repository;

import com.opensourceradar.backend.entity.Issue;
import com.opensourceradar.backend.enums.IssueStatus;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IssueRepository extends JpaRepository<Issue, UUID> {

  Optional<Issue> findByRepositoryIdAndNumber(UUID repositoryId, int number);

  List<Issue> findByStatus(IssueStatus status);

  Page<Issue> findByStatus(IssueStatus status, Pageable pageable);

  Optional<Issue> findByGithubIssueId(Long githubIssueId);

  Page<Issue> findByTitleContainingIgnoreCase(String title, Pageable pageable);
}
