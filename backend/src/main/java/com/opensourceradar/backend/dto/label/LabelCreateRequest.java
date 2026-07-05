package com.opensourceradar.backend.dto.label;

import jakarta.validation.constraints.NotBlank;

public record LabelCreateRequest(@NotBlank String name, String color, String description) {}
