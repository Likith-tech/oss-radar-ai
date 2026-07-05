package com.opensourceradar.backend.mapper;

import com.opensourceradar.backend.dto.repository.RepositoryCreateRequest;
import com.opensourceradar.backend.dto.repository.RepositoryResponse;
import com.opensourceradar.backend.dto.repository.RepositoryUpdateRequest;
import com.opensourceradar.backend.entity.Repository;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(
    componentModel = "spring",
    uses = {OrganizationMapper.class, SourceMapper.class, LanguageMapper.class})
public interface RepositoryMapper {

  @Mapping(target = "organization", ignore = true)
  @Mapping(target = "source", ignore = true)
  @Mapping(target = "primaryLanguage", ignore = true)
  Repository toEntity(RepositoryCreateRequest request);

  RepositoryResponse toResponse(Repository repository);

  @Mapping(target = "primaryLanguage", ignore = true)
  void updateEntityFromDto(RepositoryUpdateRequest request, @MappingTarget Repository repository);
}
