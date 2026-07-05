package com.opensourceradar.backend.dto.organization;

import jakarta.validation.constraints.NotBlank;

public record OrganizationCreateRequest(
    @NotBlank String name, String login, String avatarUrl, String url, String description) {}
