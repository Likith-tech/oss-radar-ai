package com.opensourceradar.backend.service;

import com.opensourceradar.backend.dto.jobopportunity.JobOpportunityCreateRequest;
import com.opensourceradar.backend.dto.jobopportunity.JobOpportunityResponse;
import com.opensourceradar.backend.dto.jobopportunity.JobOpportunityUpdateRequest;
import java.util.List;
import java.util.UUID;

public interface JobOpportunityService {

  JobOpportunityResponse createJobOpportunity(JobOpportunityCreateRequest request);

  JobOpportunityResponse updateJobOpportunity(UUID id, JobOpportunityUpdateRequest request);

  JobOpportunityResponse getJobOpportunity(UUID id);

  List<JobOpportunityResponse> getAllJobOpportunities();

  void deleteJobOpportunity(UUID id);
}
