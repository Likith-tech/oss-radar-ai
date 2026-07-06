package com.opensourceradar.backend.github.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import com.opensourceradar.backend.entity.Issue;
import com.opensourceradar.backend.enums.IssueStatus;
import com.opensourceradar.backend.github.dto.GithubIssueDto;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

class GithubIssueEntityMapperTest {

  private final GithubIssueEntityMapper mapper = new GithubIssueEntityMapperImpl();

  @Test
  void toEntity_mapsGithubIdAndOpenState() {
    GithubIssueDto dto =
        new GithubIssueDto(
            42L,
            7,
            "Fix bug",
            "body",
            "open",
            "https://x",
            null,
            List.of(),
            3,
            Instant.now(),
            Instant.now(),
            null,
            null);

    Issue issue = mapper.toEntity(dto);

    assertThat(issue.getGithubIssueId()).isEqualTo(42L);
    assertThat(issue.getNumber()).isEqualTo(7);
    assertThat(issue.getStatus()).isEqualTo(IssueStatus.OPEN);
    assertThat(issue.getId()).isNull();
  }

  @Test
  void toEntity_closedState_mapsToClosedStatus() {
    GithubIssueDto dto =
        new GithubIssueDto(
            1L,
            1,
            "t",
            "b",
            "closed",
            "u",
            null,
            List.of(),
            0,
            Instant.now(),
            Instant.now(),
            Instant.now(),
            null);

    Issue issue = mapper.toEntity(dto);

    assertThat(issue.getStatus()).isEqualTo(IssueStatus.CLOSED);
  }

  @Test
  void toEntity_pullRequestFlagged_isDetectedByDto() {
    GithubIssueDto dto =
        new GithubIssueDto(
            5L,
            2,
            "PR disguised as issue",
            "b",
            "open",
            "u",
            null,
            List.of(),
            0,
            Instant.now(),
            Instant.now(),
            null,
            new com.opensourceradar.backend.github.dto.GithubIssuePullRequestRef(
                "https://api/pulls/2"));

    assertThat(dto.isPullRequest()).isTrue();
  }
}
