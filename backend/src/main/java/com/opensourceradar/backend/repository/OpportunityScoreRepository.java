package com.opensourceradar.backend.repository;

import com.opensourceradar.backend.entity.OpportunityScore;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OpportunityScoreRepository extends JpaRepository<OpportunityScore, UUID> {

  Optional<OpportunityScore> findByOpportunityId(UUID opportunityId);
}
