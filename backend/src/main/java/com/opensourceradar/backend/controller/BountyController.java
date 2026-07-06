package com.opensourceradar.backend.controller;

import com.opensourceradar.backend.common.ApiResponse;
import com.opensourceradar.backend.common.AppConstants;
import com.opensourceradar.backend.dto.bounty.BountyResponse;
import com.opensourceradar.backend.service.BountyService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(AppConstants.API_BASE_PATH + "/bounties")
@RequiredArgsConstructor
public class BountyController {

  private final BountyService bountyService;

  @GetMapping
  public ApiResponse<List<BountyResponse>> getAllBounties() {
    return ApiResponse.ok(bountyService.getAllBounties());
  }
}
