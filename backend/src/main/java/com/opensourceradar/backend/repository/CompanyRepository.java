package com.opensourceradar.backend.repository;

import com.opensourceradar.backend.entity.Company;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompanyRepository extends JpaRepository<Company, UUID> {

  Optional<Company> findByName(String name);
}
