package com.opensourceradar.backend.dto.language;

import jakarta.validation.constraints.NotBlank;

public record LanguageCreateRequest(@NotBlank String name, String colorHex) {}
