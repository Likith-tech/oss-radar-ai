package com.opensourceradar.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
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
@Table(name = "organization")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class Organization extends BaseEntity {

  @Column(nullable = false, unique = true)
  private String name;

  @Column(unique = true)
  private String login;

  private String avatarUrl;

  private String url;

  @Column(columnDefinition = "text")
  private String description;

  @OneToMany(mappedBy = "organization")
  private List<Repository> repositories;
}
