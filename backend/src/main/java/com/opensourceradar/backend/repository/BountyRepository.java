package com.opensourceradar.backend.repository;

import com.opensourceradar.backend.entity.Bounty;
import com.opensourceradar.backend.enums.BountyStatus;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BountyRepository extends JpaRepository<Bounty, UUID> {

  List<Bounty> findByStatus(BountyStatus status);

  Page<Bounty> findByStatus(BountyStatus status, Pageable pageable);

  Optional<Bounty> findByIssueId(UUID issueId);
}
