package com.opensourceradar.backend.service;

import com.opensourceradar.backend.dto.opportunity.OpportunityCreateRequest;
import com.opensourceradar.backend.dto.opportunity.OpportunityResponse;
import com.opensourceradar.backend.dto.opportunity.OpportunityUpdateRequest;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface OpportunityService {

  OpportunityResponse createOpportunity(OpportunityCreateRequest request);

  OpportunityResponse updateOpportunity(UUID id, OpportunityUpdateRequest request);

  OpportunityResponse getOpportunity(UUID id);

  Page<OpportunityResponse> getOpportunityFeed(Pageable pageable);

  void deleteOpportunity(UUID id);
}
