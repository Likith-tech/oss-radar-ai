package com.opensourceradar.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "app_user")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class User extends BaseEntity {

  @Column(nullable = false, unique = true)
  private String email;

  @Column(nullable = false, unique = true)
  private String username;

  private String displayName;

  private String avatarUrl;

  private String passwordHash;

  @Column(nullable = false)
  private boolean active;

  @OneToOne(mappedBy = "user")
  private GithubAccount githubAccount;

  @OneToMany(mappedBy = "user")
  private List<Watchlist> watchlists;

  @OneToMany(mappedBy = "user")
  private List<SavedIssue> savedIssues;

  @OneToMany(mappedBy = "user")
  private List<Notification> notifications;

  @OneToMany(mappedBy = "user")
  private List<Contribution> contributions;
}
