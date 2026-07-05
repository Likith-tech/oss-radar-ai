package com.opensourceradar.backend.mapper;

import com.opensourceradar.backend.dto.organization.OrganizationCreateRequest;
import com.opensourceradar.backend.dto.organization.OrganizationResponse;
import com.opensourceradar.backend.dto.organization.OrganizationUpdateRequest;
import com.opensourceradar.backend.entity.Organization;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface OrganizationMapper {

  Organization toEntity(OrganizationCreateRequest request);

  OrganizationResponse toResponse(Organization organization);

  void updateEntityFromDto(
      OrganizationUpdateRequest request, @MappingTarget Organization organization);
}
