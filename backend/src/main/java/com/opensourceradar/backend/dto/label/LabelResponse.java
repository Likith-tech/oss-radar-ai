package com.opensourceradar.backend.dto.label;

import java.util.UUID;

public record LabelResponse(UUID id, String name, String color, String description) {}
