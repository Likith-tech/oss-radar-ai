package com.opensourceradar.backend.util;

import java.util.regex.Pattern;

public final class ValidationUtils {

  private static final Pattern EMAIL_PATTERN =
      Pattern.compile("^[\\w.+-]+@[\\w-]+\\.[a-zA-Z]{2,}$");

  private ValidationUtils() {}

  public static boolean isBlank(String value) {
    return value == null || value.isBlank();
  }

  public static boolean isValidEmail(String email) {
    return email != null && EMAIL_PATTERN.matcher(email).matches();
  }

  public static void requireNonBlank(String value, String fieldName) {
    if (isBlank(value)) {
      throw new IllegalArgumentException(fieldName + " must not be blank");
    }
  }
}
