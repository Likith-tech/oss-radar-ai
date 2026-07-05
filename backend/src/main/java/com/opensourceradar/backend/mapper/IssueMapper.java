package com.opensourceradar.backend.mapper;

import com.opensourceradar.backend.dto.issue.IssueCreateRequest;
import com.opensourceradar.backend.dto.issue.IssueResponse;
import com.opensourceradar.backend.dto.issue.IssueUpdateRequest;
import com.opensourceradar.backend.entity.Issue;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(
    componentModel = "spring",
    uses = {RepositoryMapper.class, LabelMapper.class})
public interface IssueMapper {

  @Mapping(target = "repository", ignore = true)
  Issue toEntity(IssueCreateRequest request);

  IssueResponse toResponse(Issue issue);

  void updateEntityFromDto(IssueUpdateRequest request, @MappingTarget Issue issue);
}
