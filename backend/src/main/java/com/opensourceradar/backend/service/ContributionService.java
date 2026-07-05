package com.opensourceradar.backend.service;

import com.opensourceradar.backend.dto.contribution.ContributionCreateRequest;
import com.opensourceradar.backend.dto.contribution.ContributionResponse;
import com.opensourceradar.backend.dto.contribution.ContributionUpdateRequest;
import java.util.List;
import java.util.UUID;

public interface ContributionService {

  ContributionResponse createContribution(ContributionCreateRequest request);

  ContributionResponse updateContribution(UUID id, ContributionUpdateRequest request);

  List<ContributionResponse> getContributionsForUser(UUID userId);
}
