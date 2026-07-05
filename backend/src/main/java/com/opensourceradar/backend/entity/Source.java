package com.opensourceradar.backend.entity;

import com.opensourceradar.backend.enums.RepositorySource;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

/**
 * Registry of ingestion platforms (GitHub, Algora, Polar.sh, IssueHunt); kept as an entity rather
 * than a fixed enum so sources can be enabled/disabled and re-pointed without a code change.
 */
@Entity
@Table(name = "source")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class Source extends BaseEntity {

  @Column(nullable = false, unique = true)
  private String name;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private RepositorySource type;

  private String baseUrl;

  private String apiBaseUrl;

  @Column(nullable = false)
  private boolean active;

  private Instant lastSyncedAt;
}
