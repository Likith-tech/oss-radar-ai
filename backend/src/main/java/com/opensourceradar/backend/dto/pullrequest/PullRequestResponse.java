package com.opensourceradar.backend.dto.pullrequest;

import com.opensourceradar.backend.enums.PullRequestState;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record PullRequestResponse(
    UUID id,
    int number,
    String title,
    String body,
    PullRequestState state,
    String htmlUrl,
    String authorLogin,
    String authorAvatarUrl,
    boolean draft,
    boolean merged,
    int reviewCount,
    String reviewStatus,
    List<String> requestedReviewerLogins,
    Boolean hasMergeConflicts,
    int filesChanged,
    int commitCount,
    int comments,
    Instant mergedAt,
    Instant closedAt,
    UUID repositoryId) {}
