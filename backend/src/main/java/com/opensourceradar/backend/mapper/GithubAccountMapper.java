package com.opensourceradar.backend.mapper;

import com.opensourceradar.backend.dto.githubaccount.GithubAccountResponse;
import com.opensourceradar.backend.entity.GithubAccount;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface GithubAccountMapper {

  GithubAccountResponse toResponse(GithubAccount account);
}
