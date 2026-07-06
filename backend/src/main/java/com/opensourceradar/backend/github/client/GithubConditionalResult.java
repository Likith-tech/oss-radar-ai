package com.opensourceradar.backend.github.client;

/**
 * Result of a conditional (ETag-aware) request: either fresh data or a 304 "not modified" signal.
 */
public record GithubConditionalResult<T>(boolean notModified, T data, String etag) {

  public static <T> GithubConditionalResult<T> unmodified() {
    return new GithubConditionalResult<>(true, null, null);
  }

  public static <T> GithubConditionalResult<T> of(T data, String etag) {
    return new GithubConditionalResult<>(false, data, etag);
  }
}
