package com.opensourceradar.backend.entity;

import com.opensourceradar.backend.enums.Difficulty;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.util.List;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

/**
 * Drives the recommendation engine's languageMatch and difficultyMatch scoring factors. Languages
 * reuse the existing {@link Language} entity so profile skills and {@code
 * Repository.primaryLanguage} compare on the same identity rather than free-text strings.
 */
@Entity
@Table(name = "user_skill_profile")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class UserSkillProfile extends BaseEntity {

  @OneToOne
  @JoinColumn(name = "user_id", nullable = false, unique = true)
  private User user;

  @ManyToMany
  @JoinTable(
      name = "user_skill_profile_language",
      joinColumns = @JoinColumn(name = "user_skill_profile_id"),
      inverseJoinColumns = @JoinColumn(name = "language_id"))
  private Set<Language> languages;

  @ElementCollection
  @CollectionTable(
      name = "user_skill_profile_interest_tag",
      joinColumns = @JoinColumn(name = "user_skill_profile_id"))
  @Column(name = "interest_tag")
  private List<String> interestTags;

  @Enumerated(EnumType.STRING)
  @Column(name = "difficulty_preference")
  private Difficulty difficultyPreference;
}
