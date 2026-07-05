package com.opensourceradar.backend.dto.company;

import java.util.UUID;

public record CompanyResponse(
    UUID id, String name, String website, String logoUrl, String description) {}
