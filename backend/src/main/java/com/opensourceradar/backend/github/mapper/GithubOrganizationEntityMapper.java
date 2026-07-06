package com.opensourceradar.backend.github.mapper;

import com.opensourceradar.backend.entity.Organization;
import com.opensourceradar.backend.github.dto.GithubOrganizationDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface GithubOrganizationEntityMapper {

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "url", source = "htmlUrl")
  @Mapping(target = "repositories", ignore = true)
  Organization toEntity(GithubOrganizationDto dto);
}
