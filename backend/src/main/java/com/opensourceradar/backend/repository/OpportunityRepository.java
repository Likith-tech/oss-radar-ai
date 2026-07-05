package com.opensourceradar.backend.repository;

import com.opensourceradar.backend.entity.Opportunity;
import com.opensourceradar.backend.enums.OpportunityType;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OpportunityRepository extends JpaRepository<Opportunity, UUID> {

  List<Opportunity> findByType(OpportunityType type);

  List<Opportunity> findBySourceId(UUID sourceId);
}
