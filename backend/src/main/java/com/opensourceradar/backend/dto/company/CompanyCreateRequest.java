package com.opensourceradar.backend.dto.company;

import jakarta.validation.constraints.NotBlank;

public record CompanyCreateRequest(
    @NotBlank String name, String website, String logoUrl, String description) {}
