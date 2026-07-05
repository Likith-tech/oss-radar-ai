package com.opensourceradar.backend.mapper;

import com.opensourceradar.backend.dto.jobopportunity.JobOpportunityCreateRequest;
import com.opensourceradar.backend.dto.jobopportunity.JobOpportunityResponse;
import com.opensourceradar.backend.dto.jobopportunity.JobOpportunityUpdateRequest;
import com.opensourceradar.backend.entity.JobOpportunity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", uses = CompanyMapper.class)
public interface JobOpportunityMapper {

  @Mapping(target = "company", ignore = true)
  JobOpportunity toEntity(JobOpportunityCreateRequest request);

  JobOpportunityResponse toResponse(JobOpportunity jobOpportunity);

  void updateEntityFromDto(
      JobOpportunityUpdateRequest request, @MappingTarget JobOpportunity jobOpportunity);
}
