package com.opensourceradar.backend.entity;

import com.opensourceradar.backend.enums.PullRequestState;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "pull_request")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class PullRequest extends BaseEntity {

  @ManyToOne
  @JoinColumn(name = "repository_id", nullable = false)
  private Repository repository;

  @Column(nullable = false)
  private int number;

  @Column(nullable = false)
  private String title;

  @Column(columnDefinition = "text")
  private String body;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private PullRequestState state;

  private String htmlUrl;

  private String authorLogin;

  private String authorAvatarUrl;

  private boolean draft;

  private boolean merged;

  private int reviewCount;

  private String reviewStatus;

  @ElementCollection
  @CollectionTable(
      name = "pull_request_requested_reviewer",
      joinColumns = @JoinColumn(name = "pull_request_id"))
  @Column(name = "reviewer_login")
  private List<String> requestedReviewerLogins;

  private Boolean hasMergeConflicts;

  private int filesChanged;

  private int commitCount;

  private int comments;

  @Column(unique = true)
  private Long githubPullRequestId;

  private Instant mergedAt;

  private Instant closedAt;
}
