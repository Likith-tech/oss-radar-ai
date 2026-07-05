package com.opensourceradar.backend.service;

import com.opensourceradar.backend.dto.githubaccount.GithubAccountResponse;
import java.util.UUID;

/** Handles GitHub OAuth linking and account lookups; API data fetching lives in {@code github}. */
public interface GithubService {

  GithubAccountResponse connectAccount(UUID userId, String githubOAuthCode);

  void disconnectAccount(UUID userId);

  GithubAccountResponse getAccountByUser(UUID userId);
}
