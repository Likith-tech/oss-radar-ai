package com.opensourceradar.backend.dto.recommendation;

/**
 * All flags default to false (no filtering) when bound from request params via the controller.
 *
 * @param beginnerFriendly keep only candidates with a beginnerFriendlinessScore at or above the
 *     threshold
 * @param highBountyPotential keep only issues/bounties with an associated open bounty (or, for the
 *     bounties endpoint, a higher relative amount)
 * @param lowCompetition issues only: keep only issues with few or no tracked Contributions already
 * @param trending repositories only: keep only repositories with an activityScore at or above the
 *     threshold
 */
public record RecommendationFilter(
    boolean beginnerFriendly,
    boolean highBountyPotential,
    boolean lowCompetition,
    boolean trending) {

  public static RecommendationFilter none() {
    return new RecommendationFilter(false, false, false, false);
  }
}
