package com.opensourceradar.backend.util;

import java.util.regex.Pattern;

public final class GithubUtils {

  private static final Pattern FULL_NAME_PATTERN = Pattern.compile("^[\\w.-]+/[\\w.-]+$");
  private static final String GITHUB_BASE_URL = "https://github.com/";

  private GithubUtils() {}

  public static boolean isValidRepoFullName(String fullName) {
    return fullName != null && FULL_NAME_PATTERN.matcher(fullName).matches();
  }

  public static String buildRepoUrl(String fullName) {
    if (!isValidRepoFullName(fullName)) {
      throw new IllegalArgumentException("Invalid repository full name: " + fullName);
    }
    return GITHUB_BASE_URL + fullName;
  }

  public static String extractOwner(String fullName) {
    if (!isValidRepoFullName(fullName)) {
      throw new IllegalArgumentException("Invalid repository full name: " + fullName);
    }
    return fullName.substring(0, fullName.indexOf('/'));
  }
}
