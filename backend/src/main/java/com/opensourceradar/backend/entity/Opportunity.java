package com.opensourceradar.backend.entity;

import com.opensourceradar.backend.enums.Difficulty;
import com.opensourceradar.backend.enums.OpportunityType;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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

/**
 * Unifying feed entity: every Issue, Bounty, and JobOpportunity surfaced to a user is represented
 * as one Opportunity so the recommendation engine and API can treat them uniformly regardless of
 * origin.
 */
@Entity
@Table(name = "opportunity")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class Opportunity extends BaseEntity {

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private OpportunityType type;

  @ManyToOne
  @JoinColumn(name = "source_id", nullable = false)
  private Source source;

  @ManyToOne
  @JoinColumn(name = "repository_id")
  private Repository repository;

  @OneToOne
  @JoinColumn(name = "issue_id")
  private Issue issue;

  @OneToOne
  @JoinColumn(name = "bounty_id")
  private Bounty bounty;

  @OneToOne
  @JoinColumn(name = "job_opportunity_id")
  private JobOpportunity jobOpportunity;

  @Column(nullable = false)
  private String title;

  @Column(columnDefinition = "text")
  private String description;

  private String url;

  @Enumerated(EnumType.STRING)
  private Difficulty difficulty;

  private Instant publishedAt;

  private Instant expiresAt;

  @OneToOne(mappedBy = "opportunity", cascade = CascadeType.ALL)
  private OpportunityScore score;

  @OneToMany(mappedBy = "relatedOpportunity")
  private List<Notification> notifications;
}
