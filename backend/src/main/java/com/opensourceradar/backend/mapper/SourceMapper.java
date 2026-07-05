package com.opensourceradar.backend.mapper;

import com.opensourceradar.backend.dto.source.SourceCreateRequest;
import com.opensourceradar.backend.dto.source.SourceResponse;
import com.opensourceradar.backend.dto.source.SourceUpdateRequest;
import com.opensourceradar.backend.entity.Source;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface SourceMapper {

  Source toEntity(SourceCreateRequest request);

  SourceResponse toResponse(Source source);

  void updateEntityFromDto(SourceUpdateRequest request, @MappingTarget Source source);
}
