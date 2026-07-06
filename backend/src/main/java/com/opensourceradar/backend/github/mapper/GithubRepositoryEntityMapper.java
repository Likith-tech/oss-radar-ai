package com.opensourceradar.backend.github.mapper;

import com.opensourceradar.backend.entity.Repository;
import com.opensourceradar.backend.github.dto.GithubRepoDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface GithubRepositoryEntityMapper {

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "url", source = "htmlUrl")
  @Mapping(target = "stars", source = "stargazersCount")
  @Mapping(target = "forks", source = "forksCount")
  @Mapping(target = "githubRepoId", source = "id")
  @Mapping(target = "licenseKey", source = "license.key")
  @Mapping(target = "licenseName", source = "license.name")
  @Mapping(target = "organization", ignore = true)
  @Mapping(target = "source", ignore = true)
  @Mapping(target = "primaryLanguage", ignore = true)
  @Mapping(target = "etag", ignore = true)
  @Mapping(target = "lastScannedAt", ignore = true)
  Repository toEntity(GithubRepoDto dto);

  /**
   * {@code topics} is excluded here: MapStruct's generated update code calls {@code
   * getTopics().clear()} on the existing target collection, but {@code Repository.topics} is a lazy
   * {@code @ElementCollection} that is frequently an uninitialized Hibernate proxy on an
   * already-detached entity (this entity is loaded and detached by a separate,
   * individually-transactional repository call before this mapper runs) — calling {@code clear()}
   * on it throws {@code LazyInitializationException}. The caller sets {@code topics} directly with
   * a plain setter instead, which replaces the reference without touching the old collection.
   */
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "url", source = "htmlUrl")
  @Mapping(target = "stars", source = "stargazersCount")
  @Mapping(target = "forks", source = "forksCount")
  @Mapping(target = "licenseKey", source = "license.key")
  @Mapping(target = "licenseName", source = "license.name")
  @Mapping(target = "organization", ignore = true)
  @Mapping(target = "source", ignore = true)
  @Mapping(target = "primaryLanguage", ignore = true)
  @Mapping(target = "githubRepoId", ignore = true)
  @Mapping(target = "etag", ignore = true)
  @Mapping(target = "lastScannedAt", ignore = true)
  @Mapping(target = "topics", ignore = true)
  void updateEntityFromDto(GithubRepoDto dto, @MappingTarget Repository repository);
}
