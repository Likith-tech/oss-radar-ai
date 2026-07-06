package com.opensourceradar.backend.dto.recommendation;

/**
 * Every factor is 0-100; fields that don't apply to a given candidate type (e.g. difficultyMatch
 * for a repository, bountyAmount for a plain issue) are simply 0 rather than omitted, so API
 * consumers get one consistent shape across issues/repositories/bounties.
 */
public record ScoreBreakdown(
    double repoHealthScore,
    double activityScore,
    double languageMatchScore,
    double difficultyMatchScore,
    double beginnerFriendlinessScore,
    double recencyScore,
    double bountyAmountScore,
    double finalScore) {}
