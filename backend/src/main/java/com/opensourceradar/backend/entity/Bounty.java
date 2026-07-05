package com.opensourceradar.backend.entity;

import com.opensourceradar.backend.enums.BountyStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "bounty")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class Bounty extends BaseEntity {

  @OneToOne
  @JoinColumn(name = "issue_id", unique = true)
  private Issue issue;

  @ManyToOne
  @JoinColumn(name = "source_id", nullable = false)
  private Source source;

  @Column(nullable = false, precision = 12, scale = 2)
  private BigDecimal amount;

  @Column(nullable = false)
  private String currency;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private BountyStatus status;

  private String url;

  @ManyToOne
  @JoinColumn(name = "claimed_by_user_id")
  private User claimedBy;

  private Instant postedAt;

  private Instant expiresAt;
}
