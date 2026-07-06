package com.opensourceradar.backend.github.mapper;

import com.opensourceradar.backend.entity.PullRequest;
import com.opensourceradar.backend.enums.PullRequestState;
import com.opensourceradar.backend.github.dto.GithubPullRequestDto;
import com.opensourceradar.backend.github.dto.GithubUserDto;
import java.util.List;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface GithubPullRequestEntityMapper {

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "githubPullRequestId", source = "id")
  @Mapping(target = "commitCount", source = "commits")
  @Mapping(target = "filesChanged", source = "changedFiles")
  @Mapping(target = "authorLogin", source = "user.login")
  @Mapping(target = "authorAvatarUrl", source = "user.avatarUrl")
  @Mapping(target = "requestedReviewerLogins", source = "requestedReviewers")
  @Mapping(target = "state", ignore = true)
  @Mapping(target = "hasMergeConflicts", ignore = true)
  @Mapping(target = "reviewCount", ignore = true)
  @Mapping(target = "reviewStatus", ignore = true)
  @Mapping(target = "repository", ignore = true)
  PullRequest toEntity(GithubPullRequestDto dto);

  /**
   * {@code requestedReviewerLogins} is excluded here for the same reason as {@code
   * Repository.topics} (see {@code GithubRepositoryEntityMapper}): it's a lazy
   * {@code @ElementCollection}, and MapStruct's generated update code calls {@code clear()} on it,
   * which throws {@code LazyInitializationException} when the target is a detached entity loaded by
   * a separate, individually-transactional repository call. The caller sets it directly with a
   * plain setter instead.
   */
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "githubPullRequestId", ignore = true)
  @Mapping(target = "commitCount", source = "commits")
  @Mapping(target = "filesChanged", source = "changedFiles")
  @Mapping(target = "authorLogin", source = "user.login")
  @Mapping(target = "authorAvatarUrl", source = "user.avatarUrl")
  @Mapping(target = "requestedReviewerLogins", ignore = true)
  @Mapping(target = "state", ignore = true)
  @Mapping(target = "hasMergeConflicts", ignore = true)
  @Mapping(target = "reviewCount", ignore = true)
  @Mapping(target = "reviewStatus", ignore = true)
  @Mapping(target = "repository", ignore = true)
  void updateEntityFromDto(GithubPullRequestDto dto, @MappingTarget PullRequest target);

  @AfterMapping
  default void applyDerivedFields(GithubPullRequestDto dto, @MappingTarget PullRequest target) {
    target.setState(resolveState(dto));
    target.setHasMergeConflicts("dirty".equalsIgnoreCase(dto.mergeableState()));
  }

  default List<String> mapReviewers(List<GithubUserDto> reviewers) {
    return reviewers == null ? List.of() : reviewers.stream().map(GithubUserDto::login).toList();
  }

  private static PullRequestState resolveState(GithubPullRequestDto dto) {
    if (dto.merged()) {
      return PullRequestState.MERGED;
    }
    if (dto.draft()) {
      return PullRequestState.DRAFT;
    }
    return "open".equalsIgnoreCase(dto.state()) ? PullRequestState.OPEN : PullRequestState.CLOSED;
  }
}
