package com.opensourceradar.backend.mapper;

import com.opensourceradar.backend.dto.opportunity.OpportunityCreateRequest;
import com.opensourceradar.backend.dto.opportunity.OpportunityResponse;
import com.opensourceradar.backend.dto.opportunity.OpportunityUpdateRequest;
import com.opensourceradar.backend.entity.Opportunity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(
    componentModel = "spring",
    uses = {SourceMapper.class, OpportunityScoreMapper.class})
public interface OpportunityMapper {

  @Mapping(target = "source", ignore = true)
  @Mapping(target = "repository", ignore = true)
  @Mapping(target = "issue", ignore = true)
  @Mapping(target = "bounty", ignore = true)
  @Mapping(target = "jobOpportunity", ignore = true)
  Opportunity toEntity(OpportunityCreateRequest request);

  OpportunityResponse toResponse(Opportunity opportunity);

  void updateEntityFromDto(
      OpportunityUpdateRequest request, @MappingTarget Opportunity opportunity);
}
