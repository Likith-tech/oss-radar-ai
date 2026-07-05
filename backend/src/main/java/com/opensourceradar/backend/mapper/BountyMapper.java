package com.opensourceradar.backend.mapper;

import com.opensourceradar.backend.dto.bounty.BountyCreateRequest;
import com.opensourceradar.backend.dto.bounty.BountyResponse;
import com.opensourceradar.backend.dto.bounty.BountyUpdateRequest;
import com.opensourceradar.backend.entity.Bounty;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", uses = SourceMapper.class)
public interface BountyMapper {

  @Mapping(target = "issue", ignore = true)
  @Mapping(target = "source", ignore = true)
  Bounty toEntity(BountyCreateRequest request);

  @Mapping(source = "issue.id", target = "issueId")
  BountyResponse toResponse(Bounty bounty);

  @Mapping(target = "claimedBy", ignore = true)
  void updateEntityFromDto(BountyUpdateRequest request, @MappingTarget Bounty bounty);
}
