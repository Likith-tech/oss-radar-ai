package com.opensourceradar.backend.util;

import java.time.Duration;
import java.time.Instant;
import java.time.format.DateTimeFormatter;

public final class DateUtils {

  private DateUtils() {}

  public static boolean isExpired(Instant expiresAt) {
    return expiresAt != null && expiresAt.isBefore(Instant.now());
  }

  public static String formatIso(Instant instant) {
    return instant == null ? null : DateTimeFormatter.ISO_INSTANT.format(instant);
  }

  public static long daysBetween(Instant start, Instant end) {
    return Duration.between(start, end).toDays();
  }
}
