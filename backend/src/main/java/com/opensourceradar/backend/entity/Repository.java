package com.opensourceradar.backend.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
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
@Table(name = "repository")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class Repository extends BaseEntity {

  @ManyToOne
  @JoinColumn(name = "organization_id")
  private Organization organization;

  @ManyToOne
  @JoinColumn(name = "source_id", nullable = false)
  private Source source;

  @ManyToOne
  @JoinColumn(name = "language_id")
  private Language primaryLanguage;

  @Column(nullable = false)
  private String name;

  @Column(nullable = false, unique = true)
  private String fullName;

  private String url;

  @Column(columnDefinition = "text")
  private String description;

  private int stars;

  private int forks;

  @Column(unique = true)
  private Long githubRepoId;

  private String defaultBranch;

  private boolean archived;

  private String visibility;

  private String licenseKey;

  private String licenseName;

  private int openIssuesCount;

  private int watchersCount;

  private int subscribersCount;

  @ElementCollection
  @CollectionTable(name = "repository_topic", joinColumns = @JoinColumn(name = "repository_id"))
  @Column(name = "topic")
  private List<String> topics;

  /** Last GitHub API ETag observed for this repository, enabling conditional (304) re-scans. */
  private String etag;

  private Instant lastScannedAt;

  @OneToMany(mappedBy = "repository")
  private List<Issue> issues;

  @OneToMany(mappedBy = "repository")
  private List<Watchlist> watchlists;

  @OneToMany(mappedBy = "repository")
  private List<Contribution> contributions;

  @OneToMany(mappedBy = "repository")
  private List<PullRequest> pullRequests;

  @OneToOne(mappedBy = "repository")
  private RepositoryMetrics metrics;
}
