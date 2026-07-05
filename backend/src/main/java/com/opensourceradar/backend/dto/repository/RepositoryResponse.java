package com.opensourceradar.backend.dto.repository;

import com.opensourceradar.backend.dto.language.LanguageResponse;
import com.opensourceradar.backend.dto.organization.OrganizationResponse;
import com.opensourceradar.backend.dto.source.SourceResponse;
import java.util.UUID;

public record RepositoryResponse(
    UUID id,
    String name,
    String fullName,
    String url,
    String description,
    int stars,
    int forks,
    OrganizationResponse organization,
    SourceResponse source,
    LanguageResponse primaryLanguage) {}
