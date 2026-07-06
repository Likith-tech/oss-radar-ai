package com.opensourceradar.backend.mapper;

import com.opensourceradar.backend.dto.pullrequest.PullRequestResponse;
import com.opensourceradar.backend.entity.PullRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PullRequestMapper {

  @Mapping(source = "repository.id", target = "repositoryId")
  PullRequestResponse toResponse(PullRequest pullRequest);
}
