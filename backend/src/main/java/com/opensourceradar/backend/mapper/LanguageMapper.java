package com.opensourceradar.backend.mapper;

import com.opensourceradar.backend.dto.language.LanguageCreateRequest;
import com.opensourceradar.backend.dto.language.LanguageResponse;
import com.opensourceradar.backend.dto.language.LanguageUpdateRequest;
import com.opensourceradar.backend.entity.Language;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface LanguageMapper {

  Language toEntity(LanguageCreateRequest request);

  LanguageResponse toResponse(Language language);

  void updateEntityFromDto(LanguageUpdateRequest request, @MappingTarget Language language);
}
