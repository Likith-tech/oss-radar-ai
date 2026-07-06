package com.opensourceradar.backend.github.mapper;

import com.opensourceradar.backend.entity.Issue;
import com.opensourceradar.backend.enums.IssueStatus;
import com.opensourceradar.backend.github.dto.GithubIssueDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public interface GithubIssueEntityMapper {

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "githubIssueId", source = "id")
  @Mapping(target = "status", source = "state", qualifiedByName = "mapIssueState")
  @Mapping(target = "difficulty", ignore = true)
  @Mapping(target = "repository", ignore = true)
  @Mapping(target = "labels", ignore = true)
  Issue toEntity(GithubIssueDto dto);

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "status", source = "state", qualifiedByName = "mapIssueState")
  @Mapping(target = "difficulty", ignore = true)
  @Mapping(target = "repository", ignore = true)
  @Mapping(target = "labels", ignore = true)
  @Mapping(target = "githubIssueId", ignore = true)
  void updateEntityFromDto(GithubIssueDto dto, @MappingTarget Issue issue);

  @Named("mapIssueState")
  static IssueStatus mapIssueState(String githubState) {
    return "closed".equalsIgnoreCase(githubState) ? IssueStatus.CLOSED : IssueStatus.OPEN;
  }
}
