package com.opensourceradar.backend.repository;

import com.opensourceradar.backend.entity.SavedIssue;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SavedIssueRepository extends JpaRepository<SavedIssue, UUID> {

  List<SavedIssue> findByUserId(UUID userId);

  Optional<SavedIssue> findByUserIdAndIssueId(UUID userId, UUID issueId);
}
