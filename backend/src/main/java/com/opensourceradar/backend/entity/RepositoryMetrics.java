package com.opensourceradar.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

/** Computed by RepositoryAnalyzerService; never created or edited via the public API. */
@Entity
@Table(name = "repository_metrics")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class RepositoryMetrics extends BaseEntity {

  @OneToOne
  @JoinColumn(name = "repository_id", nullable = false, unique = true)
  private Repository repository;

  private Double popularityScore;

  private Double communityScore;

  private Double maintenanceScore;

  private Double contributionScore;

  private Double velocityScore;

  private Double beginnerFriendlinessScore;

  @Column(nullable = false)
  private Double healthScore;

  private int contributorsCount;

  private int releasesCount;

  private Instant latestCommitAt;

  @Column(nullable = false)
  private Instant computedAt;

  private String modelVersion;
}
