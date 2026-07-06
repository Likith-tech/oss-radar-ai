package com.opensourceradar.backend.mapper;

import com.opensourceradar.backend.dto.repositorymetrics.RepositoryMetricsResponse;
import com.opensourceradar.backend.entity.RepositoryMetrics;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface RepositoryMetricsMapper {

  @Mapping(source = "repository.id", target = "repositoryId")
  RepositoryMetricsResponse toResponse(RepositoryMetrics repositoryMetrics);
}
