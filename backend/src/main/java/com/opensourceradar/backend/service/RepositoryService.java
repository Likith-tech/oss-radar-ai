package com.opensourceradar.backend.service;

import com.opensourceradar.backend.dto.repository.RepositoryCreateRequest;
import com.opensourceradar.backend.dto.repository.RepositoryResponse;
import com.opensourceradar.backend.dto.repository.RepositoryUpdateRequest;
import java.util.List;
import java.util.UUID;

public interface RepositoryService {

  RepositoryResponse createRepository(RepositoryCreateRequest request);

  RepositoryResponse updateRepository(UUID id, RepositoryUpdateRequest request);

  RepositoryResponse getRepository(UUID id);

  List<RepositoryResponse> getRepositoriesByOrganization(UUID organizationId);

  List<RepositoryResponse> getAllRepositories();

  void deleteRepository(UUID id);
}
