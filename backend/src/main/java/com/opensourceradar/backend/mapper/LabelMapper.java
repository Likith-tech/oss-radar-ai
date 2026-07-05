package com.opensourceradar.backend.mapper;

import com.opensourceradar.backend.dto.label.LabelCreateRequest;
import com.opensourceradar.backend.dto.label.LabelResponse;
import com.opensourceradar.backend.dto.label.LabelUpdateRequest;
import com.opensourceradar.backend.entity.Label;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface LabelMapper {

  Label toEntity(LabelCreateRequest request);

  LabelResponse toResponse(Label label);

  void updateEntityFromDto(LabelUpdateRequest request, @MappingTarget Label label);
}
