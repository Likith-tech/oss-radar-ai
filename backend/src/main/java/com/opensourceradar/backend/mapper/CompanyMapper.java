package com.opensourceradar.backend.mapper;

import com.opensourceradar.backend.dto.company.CompanyCreateRequest;
import com.opensourceradar.backend.dto.company.CompanyResponse;
import com.opensourceradar.backend.dto.company.CompanyUpdateRequest;
import com.opensourceradar.backend.entity.Company;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface CompanyMapper {

  Company toEntity(CompanyCreateRequest request);

  CompanyResponse toResponse(Company company);

  void updateEntityFromDto(CompanyUpdateRequest request, @MappingTarget Company company);
}
