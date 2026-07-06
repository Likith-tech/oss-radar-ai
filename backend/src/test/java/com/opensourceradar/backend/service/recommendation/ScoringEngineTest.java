package com.opensourceradar.backend.service.recommendation;

import static org.assertj.core.api.Assertions.assertThat;

import com.opensourceradar.backend.dto.recommendation.ScoreBreakdown;
import com.opensourceradar.backend.entity.Bounty;
import com.opensourceradar.backend.entity.Issue;
import com.opensourceradar.backend.entity.Label;
import com.opensourceradar.backend.entity.Language;
import com.opensourceradar.backend.entity.Repository;
import com.opensourceradar.backend.entity.RepositoryMetrics;
import com.opensourceradar.backend.entity.UserSkillProfile;
import com.opensourceradar.backend.enums.Difficulty;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ScoringEngineTest {

  private final ScoringEngine scoringEngine = new ScoringEngine();

  @Test
  void scoreIssue_languageAndDifficultyMatch_scoreHigh() {
    Language java = Language.builder().name("Java").build();
    Repository repo =
        Repository.builder()
            .primaryLanguage(java)
            .metrics(RepositoryMetrics.builder().healthScore(80.0).velocityScore(70.0).build())
            .build();
    Issue issue =
        Issue.builder()
            .repository(repo)
            .difficulty(Difficulty.INTERMEDIATE)
            .labels(Set.of())
            .build();
    UserSkillProfile profile =
        UserSkillProfile.builder()
            .languages(Set.of(java))
            .difficultyPreference(Difficulty.INTERMEDIATE)
            .build();

    ScoreBreakdown score = scoringEngine.scoreIssue(profile, issue);

    assertThat(score.languageMatchScore()).isEqualTo(100.0);
    assertThat(score.difficultyMatchScore()).isEqualTo(100.0);
    assertThat(score.repoHealthScore()).isEqualTo(80.0);
    assertThat(score.activityScore()).isEqualTo(70.0);
    assertThat(score.finalScore()).isGreaterThan(0.0);
  }

  @Test
  void scoreIssue_languageMismatch_scoresLow() {
    Language java = Language.builder().name("Java").build();
    Language python = Language.builder().name("Python").build();
    Repository repo = Repository.builder().primaryLanguage(python).build();
    Issue issue = Issue.builder().repository(repo).labels(Set.of()).build();
    UserSkillProfile profile = UserSkillProfile.builder().languages(Set.of(java)).build();

    ScoreBreakdown score = scoringEngine.scoreIssue(profile, issue);

    assertThat(score.languageMatchScore()).isEqualTo(20.0);
  }

  @Test
  void scoreIssue_noProfile_usesNeutralDefaults() {
    Repository repo = Repository.builder().build();
    Issue issue = Issue.builder().repository(repo).labels(Set.of()).build();

    ScoreBreakdown score = scoringEngine.scoreIssue(null, issue);

    assertThat(score.languageMatchScore()).isEqualTo(50.0);
    assertThat(score.difficultyMatchScore()).isEqualTo(50.0);
    assertThat(score.repoHealthScore()).isEqualTo(50.0);
    assertThat(score.activityScore()).isEqualTo(50.0);
  }

  @Test
  void scoreIssue_beginnerLabel_boostsBeginnerScore() {
    Label goodFirstIssue = Label.builder().name("good first issue").build();
    Repository repo = Repository.builder().build();
    Issue issue = Issue.builder().repository(repo).labels(Set.of(goodFirstIssue)).build();

    ScoreBreakdown score = scoringEngine.scoreIssue(null, issue);

    assertThat(score.beginnerFriendlinessScore()).isEqualTo(100.0);
  }

  @Test
  void scoreIssue_difficultyOneLevelOff_scoresPartialCredit() {
    Repository repo = Repository.builder().build();
    Issue issue =
        Issue.builder().repository(repo).difficulty(Difficulty.ADVANCED).labels(Set.of()).build();
    UserSkillProfile profile =
        UserSkillProfile.builder().difficultyPreference(Difficulty.INTERMEDIATE).build();

    ScoreBreakdown score = scoringEngine.scoreIssue(profile, issue);

    assertThat(score.difficultyMatchScore()).isEqualTo(60.0);
  }

  @Test
  void scoreRepository_usesRepositoryMetricsDirectly() {
    RepositoryMetrics metrics =
        RepositoryMetrics.builder()
            .healthScore(90.0)
            .velocityScore(80.0)
            .beginnerFriendlinessScore(40.0)
            .build();
    Repository repo = Repository.builder().metrics(metrics).build();

    ScoreBreakdown score = scoringEngine.scoreRepository(null, repo);

    assertThat(score.repoHealthScore()).isEqualTo(90.0);
    assertThat(score.activityScore()).isEqualTo(80.0);
    assertThat(score.beginnerFriendlinessScore()).isEqualTo(40.0);
  }

  @Test
  void scoreBounty_withLinkedIssue_combinesIssueScoreAndAmount() {
    Repository repo =
        Repository.builder()
            .metrics(RepositoryMetrics.builder().healthScore(100.0).velocityScore(100.0).build())
            .build();
    Issue issue = Issue.builder().repository(repo).labels(Set.of()).build();
    Bounty bounty = Bounty.builder().issue(issue).amount(new BigDecimal("500")).build();

    ScoreBreakdown score = scoringEngine.scoreBounty(null, bounty);

    assertThat(score.bountyAmountScore()).isGreaterThan(0.0);
    assertThat(score.finalScore()).isGreaterThan(0.0);
  }

  @Test
  void scoreBounty_withoutLinkedIssue_usesAmountAndRecencyOnly() {
    Bounty bounty = Bounty.builder().amount(new BigDecimal("1000")).postedAt(Instant.now()).build();

    ScoreBreakdown score = scoringEngine.scoreBounty(null, bounty);

    assertThat(score.repoHealthScore()).isZero();
    assertThat(score.bountyAmountScore()).isGreaterThan(0.0);
    assertThat(score.recencyScore()).isGreaterThan(90.0);
  }
}
