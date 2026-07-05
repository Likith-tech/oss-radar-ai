package com.opensourceradar.backend.entity;

import com.opensourceradar.backend.enums.Difficulty;
import com.opensourceradar.backend.enums.IssueStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "issue")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class Issue extends BaseEntity {

  @ManyToOne
  @JoinColumn(name = "repository_id", nullable = false)
  private Repository repository;

  @Column(nullable = false)
  private int number;

  @Column(nullable = false)
  private String title;

  @Column(columnDefinition = "text")
  private String body;

  private String url;

  private String htmlUrl;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private IssueStatus status;

  @Enumerated(EnumType.STRING)
  private Difficulty difficulty;

  @Column(unique = true)
  private Long githubIssueId;

  private Instant closedAt;

  @ManyToMany
  @JoinTable(
      name = "issue_label",
      joinColumns = @JoinColumn(name = "issue_id"),
      inverseJoinColumns = @JoinColumn(name = "label_id"))
  private Set<Label> labels;

  @OneToMany(mappedBy = "issue")
  private List<SavedIssue> savedByUsers;

  @OneToMany(mappedBy = "issue")
  private List<Contribution> contributions;
}
