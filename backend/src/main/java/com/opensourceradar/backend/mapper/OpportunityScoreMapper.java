package com.opensourceradar.backend.mapper;

import com.opensourceradar.backend.dto.opportunityscore.OpportunityScoreResponse;
import com.opensourceradar.backend.entity.OpportunityScore;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface OpportunityScoreMapper {

  OpportunityScoreResponse toResponse(OpportunityScore score);
}
