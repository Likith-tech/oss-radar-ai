package com.opensourceradar.backend.mapper;

import com.opensourceradar.backend.dto.contribution.ContributionCreateRequest;
import com.opensourceradar.backend.dto.contribution.ContributionResponse;
import com.opensourceradar.backend.dto.contribution.ContributionUpdateRequest;
import com.opensourceradar.backend.entity.Contribution;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface ContributionMapper {

  @Mapping(target = "repository", ignore = true)
  @Mapping(target = "issue", ignore = true)
  Contribution toEntity(ContributionCreateRequest request);

  @Mapping(source = "repository.id", target = "repositoryId")
  @Mapping(source = "issue.id", target = "issueId")
  ContributionResponse toResponse(Contribution contribution);

  void updateEntityFromDto(
      ContributionUpdateRequest request, @MappingTarget Contribution contribution);
}
