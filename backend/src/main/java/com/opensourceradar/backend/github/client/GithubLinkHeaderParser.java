package com.opensourceradar.backend.github.client;

import java.util.Optional;

/** Parses GitHub's RFC 5988 {@code Link} response header to find the "next page" URL. */
final class GithubLinkHeaderParser {

  private GithubLinkHeaderParser() {}

  static Optional<String> parseNextLink(String linkHeaderValue) {
    if (linkHeaderValue == null || linkHeaderValue.isBlank()) {
      return Optional.empty();
    }
    for (String part : linkHeaderValue.split(",")) {
      String[] segments = part.trim().split(";");
      if (segments.length < 2) {
        continue;
      }
      String url = segments[0].trim().replaceAll("^<|>$", "");
      for (int i = 1; i < segments.length; i++) {
        if (segments[i].trim().equals("rel=\"next\"")) {
          return Optional.of(url);
        }
      }
    }
    return Optional.empty();
  }
}
