package com.opensourceradar.backend.repository;

import com.opensourceradar.backend.entity.JobOpportunity;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobOpportunityRepository extends JpaRepository<JobOpportunity, UUID> {

  List<JobOpportunity> findByCompanyId(UUID companyId);
}
