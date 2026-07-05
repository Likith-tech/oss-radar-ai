package com.opensourceradar.backend.service;

import com.opensourceradar.backend.dto.company.CompanyCreateRequest;
import com.opensourceradar.backend.dto.company.CompanyResponse;
import com.opensourceradar.backend.dto.company.CompanyUpdateRequest;
import java.util.List;
import java.util.UUID;

public interface CompanyService {

  CompanyResponse createCompany(CompanyCreateRequest request);

  CompanyResponse updateCompany(UUID id, CompanyUpdateRequest request);

  CompanyResponse getCompany(UUID id);

  List<CompanyResponse> getAllCompanies();

  void deleteCompany(UUID id);
}
