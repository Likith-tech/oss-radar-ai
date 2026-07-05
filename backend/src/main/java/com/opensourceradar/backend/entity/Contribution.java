package com.opensourceradar.backend.entity;

import com.opensourceradar.backend.enums.IssueStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "contribution")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class Contribution extends BaseEntity {

  @ManyToOne
  @JoinColumn(name = "user_id", nullable = false)
  private User user;

  @ManyToOne
  @JoinColumn(name = "repository_id", nullable = false)
  private Repository repository;

  @ManyToOne
  @JoinColumn(name = "issue_id")
  private Issue issue;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private IssueStatus status;

  private Instant submittedAt;

  private Instant mergedAt;

  private Integer pointsAwarded;
}
