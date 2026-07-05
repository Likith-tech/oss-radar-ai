package com.opensourceradar.backend.service;

import com.opensourceradar.backend.dto.organization.OrganizationCreateRequest;
import com.opensourceradar.backend.dto.organization.OrganizationResponse;
import com.opensourceradar.backend.dto.organization.OrganizationUpdateRequest;
import java.util.List;
import java.util.UUID;

public interface OrganizationService {

  OrganizationResponse createOrganization(OrganizationCreateRequest request);

  OrganizationResponse updateOrganization(UUID id, OrganizationUpdateRequest request);

  OrganizationResponse getOrganization(UUID id);

  List<OrganizationResponse> getAllOrganizations();

  void deleteOrganization(UUID id);
}
