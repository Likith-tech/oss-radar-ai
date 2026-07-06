package com.opensourceradar.backend.service;

import com.opensourceradar.backend.dto.organization.OrganizationCreateRequest;
import com.opensourceradar.backend.dto.organization.OrganizationResponse;
import com.opensourceradar.backend.dto.organization.OrganizationUpdateRequest;
import com.opensourceradar.backend.entity.Organization;
import com.opensourceradar.backend.exception.ResourceNotFoundException;
import com.opensourceradar.backend.mapper.OrganizationMapper;
import com.opensourceradar.backend.repository.OrganizationRepository;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class OrganizationServiceImpl implements OrganizationService {

  private final OrganizationRepository organizationRepository;
  private final OrganizationMapper organizationMapper;

  @Override
  public OrganizationResponse createOrganization(OrganizationCreateRequest request) {
    Organization organization = organizationMapper.toEntity(request);
    return organizationMapper.toResponse(organizationRepository.save(organization));
  }

  @Override
  public OrganizationResponse updateOrganization(UUID id, OrganizationUpdateRequest request) {
    Organization organization =
        organizationRepository
            .findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Organization not found: " + id));
    organizationMapper.updateEntityFromDto(request, organization);
    return organizationMapper.toResponse(organizationRepository.save(organization));
  }

  @Override
  @Transactional(readOnly = true)
  public OrganizationResponse getOrganization(UUID id) {
    return organizationMapper.toResponse(
        organizationRepository
            .findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Organization not found: " + id)));
  }

  @Override
  @Transactional(readOnly = true)
  public List<OrganizationResponse> getAllOrganizations() {
    return organizationRepository.findAll().stream().map(organizationMapper::toResponse).toList();
  }

  @Override
  public void deleteOrganization(UUID id) {
    if (!organizationRepository.existsById(id)) {
      throw new ResourceNotFoundException("Organization not found: " + id);
    }
    organizationRepository.deleteById(id);
  }
}
