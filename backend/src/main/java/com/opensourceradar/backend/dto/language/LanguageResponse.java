package com.opensourceradar.backend.dto.language;

import java.util.UUID;

public record LanguageResponse(UUID id, String name, String colorHex) {}
