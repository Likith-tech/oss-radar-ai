package com.opensourceradar.backend.enums;

/**
 * Platform an ingested {@code Source} represents. Kept distinct from the {@code Source} entity so
 * the same platform type can be looked up/configured without a fixed enum change.
 */
public enum RepositorySource {
  GITHUB,
  ALGORA,
  POLAR,
  ISSUEHUNT
}
