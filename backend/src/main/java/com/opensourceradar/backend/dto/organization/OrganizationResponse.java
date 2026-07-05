package com.opensourceradar.backend.dto.organization;

import java.util.UUID;

public record OrganizationResponse(
    UUID id, String name, String login, String avatarUrl, String url, String description) {}
