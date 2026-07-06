package com.opensourceradar.backend.service.recommendation;

import com.opensourceradar.backend.dto.recommendation.ScoreBreakdown;
import com.opensourceradar.backend.entity.Bounty;
import com.opensourceradar.backend.entity.Issue;
import com.opensourceradar.backend.entity.Language;
import com.opensourceradar.backend.entity.Repository;
import com.opensourceradar.backend.entity.RepositoryMetrics;
import com.opensourceradar.backend.entity.UserSkillProfile;
import com.opensourceradar.backend.enums.Difficulty;
import com.opensourceradar.backend.util.DateUtils;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Locale;
import java.util.Set;
import org.springframework.stereotype.Component;

/**
 * Pure, stateless scoring: no external AI calls, no randomness. Every factor is a deterministic
 * function of already-persisted Phase 3/4 data (RepositoryMetrics, Issue/PR-derived signals) plus
 * the user's {@link UserSkillProfile}. Missing inputs (no profile yet, repository not analyzed yet)
 * fall back to a neutral 50/100 rather than zeroing out or throwing, so recommendations still work
 * — just less personalized — before a user or a repository has full data.
 */
@Component
public class ScoringEngine {

  private static final double ISSUE_REPO_HEALTH_WEIGHT = 0.25;
  private static final double ISSUE_ACTIVITY_WEIGHT = 0.20;
  private static final double ISSUE_LANGUAGE_WEIGHT = 0.20;
  private static final double ISSUE_DIFFICULTY_WEIGHT = 0.15;
  private static final double ISSUE_BEGINNER_WEIGHT = 0.10;
  private static final double ISSUE_RECENCY_WEIGHT = 0.10;

  private static final double REPO_HEALTH_WEIGHT = 0.30;
  private static final double REPO_ACTIVITY_WEIGHT = 0.25;
  private static final double REPO_LANGUAGE_WEIGHT = 0.25;
  private static final double REPO_BEGINNER_WEIGHT = 0.10;
  private static final double REPO_RECENCY_WEIGHT = 0.10;

  private static final double BOUNTY_LINKED_ISSUE_WEIGHT = 0.70;
  private static final double BOUNTY_AMOUNT_WEIGHT_LINKED = 0.30;
  private static final double BOUNTY_AMOUNT_WEIGHT_UNLINKED = 0.60;
  private static final double BOUNTY_RECENCY_WEIGHT_UNLINKED = 0.40;

  private static final double NEUTRAL_SCORE = 50.0;
  private static final double RECENCY_DECAY_PER_DAY = 1.5;
  private static final Set<String> BEGINNER_LABEL_KEYWORDS =
      Set.of(
          "good first issue",
          "good-first-issue",
          "help wanted",
          "help-wanted",
          "beginner",
          "starter");

  public ScoreBreakdown scoreIssue(UserSkillProfile profile, Issue issue) {
    Repository repository = issue.getRepository();
    RepositoryMetrics metrics = repository != null ? repository.getMetrics() : null;

    double repoHealth = valueOrNeutral(metrics == null ? null : metrics.getHealthScore());
    double activity = valueOrNeutral(metrics == null ? null : metrics.getVelocityScore());
    double languageMatch =
        scoreLanguageMatch(profile, repository == null ? null : repository.getPrimaryLanguage());
    double difficultyMatch = scoreDifficultyMatch(profile, issue.getDifficulty());
    double beginnerBoost = hasBeginnerLabel(issue) ? 100.0 : 0.0;
    double recency = scoreRecency(issue.getUpdatedAt());

    double finalScore =
        repoHealth * ISSUE_REPO_HEALTH_WEIGHT
            + activity * ISSUE_ACTIVITY_WEIGHT
            + languageMatch * ISSUE_LANGUAGE_WEIGHT
            + difficultyMatch * ISSUE_DIFFICULTY_WEIGHT
            + beginnerBoost * ISSUE_BEGINNER_WEIGHT
            + recency * ISSUE_RECENCY_WEIGHT;

    return new ScoreBreakdown(
        repoHealth,
        activity,
        languageMatch,
        difficultyMatch,
        beginnerBoost,
        recency,
        0.0,
        round(finalScore));
  }

  public ScoreBreakdown scoreRepository(UserSkillProfile profile, Repository repository) {
    RepositoryMetrics metrics = repository.getMetrics();

    double repoHealth = valueOrNeutral(metrics == null ? null : metrics.getHealthScore());
    double activity = valueOrNeutral(metrics == null ? null : metrics.getVelocityScore());
    double languageMatch = scoreLanguageMatch(profile, repository.getPrimaryLanguage());
    double beginnerFriendliness =
        valueOrNeutral(metrics == null ? null : metrics.getBeginnerFriendlinessScore());
    Instant recencyAnchor =
        metrics != null && metrics.getLatestCommitAt() != null
            ? metrics.getLatestCommitAt()
            : repository.getLastScannedAt();
    double recency = scoreRecency(recencyAnchor);

    double finalScore =
        repoHealth * REPO_HEALTH_WEIGHT
            + activity * REPO_ACTIVITY_WEIGHT
            + languageMatch * REPO_LANGUAGE_WEIGHT
            + beginnerFriendliness * REPO_BEGINNER_WEIGHT
            + recency * REPO_RECENCY_WEIGHT;

    return new ScoreBreakdown(
        repoHealth,
        activity,
        languageMatch,
        0.0,
        beginnerFriendliness,
        recency,
        0.0,
        round(finalScore));
  }

  public ScoreBreakdown scoreBounty(UserSkillProfile profile, Bounty bounty) {
    double bountyAmount = scoreBountyAmount(bounty.getAmount());
    Issue issue = bounty.getIssue();

    if (issue != null) {
      ScoreBreakdown issueScore = scoreIssue(profile, issue);
      double finalScore =
          issueScore.finalScore() * BOUNTY_LINKED_ISSUE_WEIGHT
              + bountyAmount * BOUNTY_AMOUNT_WEIGHT_LINKED;
      return new ScoreBreakdown(
          issueScore.repoHealthScore(),
          issueScore.activityScore(),
          issueScore.languageMatchScore(),
          issueScore.difficultyMatchScore(),
          issueScore.beginnerFriendlinessScore(),
          issueScore.recencyScore(),
          bountyAmount,
          round(finalScore));
    }

    double recency = scoreRecency(bounty.getPostedAt());
    double finalScore =
        bountyAmount * BOUNTY_AMOUNT_WEIGHT_UNLINKED + recency * BOUNTY_RECENCY_WEIGHT_UNLINKED;
    return new ScoreBreakdown(0.0, 0.0, 0.0, 0.0, 0.0, recency, bountyAmount, round(finalScore));
  }

  private double scoreLanguageMatch(UserSkillProfile profile, Language repoLanguage) {
    if (profile == null || profile.getLanguages() == null || profile.getLanguages().isEmpty()) {
      return NEUTRAL_SCORE;
    }
    if (repoLanguage == null) {
      return 30.0;
    }
    boolean match =
        profile.getLanguages().stream()
            .anyMatch(lang -> lang.getName().equalsIgnoreCase(repoLanguage.getName()));
    return match ? 100.0 : 20.0;
  }

  private double scoreDifficultyMatch(UserSkillProfile profile, Difficulty issueDifficulty) {
    if (profile == null || profile.getDifficultyPreference() == null || issueDifficulty == null) {
      return NEUTRAL_SCORE;
    }
    int distance =
        Math.abs(issueDifficulty.ordinal() - profile.getDifficultyPreference().ordinal());
    return switch (distance) {
      case 0 -> 100.0;
      case 1 -> 60.0;
      case 2 -> 30.0;
      default -> 10.0;
    };
  }

  private boolean hasBeginnerLabel(Issue issue) {
    if (issue.getLabels() == null) {
      return false;
    }
    return issue.getLabels().stream()
        .map(label -> label.getName().toLowerCase(Locale.ROOT))
        .anyMatch(name -> BEGINNER_LABEL_KEYWORDS.stream().anyMatch(name::contains));
  }

  private double scoreRecency(Instant anchor) {
    if (anchor == null) {
      return NEUTRAL_SCORE;
    }
    long daysSince = DateUtils.daysBetween(anchor, Instant.now());
    return clamp(100 - daysSince * RECENCY_DECAY_PER_DAY);
  }

  private double scoreBountyAmount(BigDecimal amount) {
    if (amount == null) {
      return 0.0;
    }
    return clamp(Math.log10(amount.doubleValue() + 1) * 25);
  }

  private double valueOrNeutral(Double value) {
    return value != null ? value : NEUTRAL_SCORE;
  }

  private double clamp(double value) {
    return Math.max(0.0, Math.min(100.0, value));
  }

  private double round(double value) {
    return Math.round(value * 100.0) / 100.0;
  }
}
