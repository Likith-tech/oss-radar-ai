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

/** Written only by the AI recommendation engine; never created or edited via the public API. */
@Entity
@Table(name = "opportunity_score")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class OpportunityScore extends BaseEntity {

  @OneToOne
  @JoinColumn(name = "opportunity_id", nullable = false, unique = true)
  private Opportunity opportunity;

  @Column(nullable = false)
  private Double overallScore;

  private Double difficultyScore;

  private Double relevanceScore;

  private Double freshnessScore;

  private String modelVersion;

  private Instant computedAt;
}
