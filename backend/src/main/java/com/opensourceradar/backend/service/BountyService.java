package com.opensourceradar.backend.service;

import com.opensourceradar.backend.dto.bounty.BountyCreateRequest;
import com.opensourceradar.backend.dto.bounty.BountyResponse;
import com.opensourceradar.backend.dto.bounty.BountyUpdateRequest;
import java.util.List;
import java.util.UUID;

public interface BountyService {

  BountyResponse createBounty(BountyCreateRequest request);

  BountyResponse updateBounty(UUID id, BountyUpdateRequest request);

  BountyResponse getBounty(UUID id);

  List<BountyResponse> getAllBounties();

  BountyResponse claimBounty(UUID bountyId, UUID userId);

  void deleteBounty(UUID id);
}
