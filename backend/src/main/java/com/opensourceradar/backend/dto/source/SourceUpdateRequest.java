package com.opensourceradar.backend.dto.source;

public record SourceUpdateRequest(String baseUrl, String apiBaseUrl, Boolean active) {}
