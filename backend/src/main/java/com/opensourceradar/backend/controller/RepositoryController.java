package com.opensourceradar.backend.controller;

import com.opensourceradar.backend.common.ApiResponse;
import com.opensourceradar.backend.common.AppConstants;
import com.opensourceradar.backend.dto.repository.RepositoryResponse;
import com.opensourceradar.backend.service.RepositoryService;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(AppConstants.API_BASE_PATH + "/repositories")
@RequiredArgsConstructor
public class RepositoryController {

  private final RepositoryService repositoryService;

  @GetMapping
  public ApiResponse<List<RepositoryResponse>> getAllRepositories() {
    return ApiResponse.ok(repositoryService.getAllRepositories());
  }

  @GetMapping("/{id}")
  public ApiResponse<RepositoryResponse> getRepository(@PathVariable UUID id) {
    return ApiResponse.ok(repositoryService.getRepository(id));
  }
}
