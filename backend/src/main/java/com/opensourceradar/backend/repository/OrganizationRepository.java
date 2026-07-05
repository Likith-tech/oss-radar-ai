package com.opensourceradar.backend.repository;

import com.opensourceradar.backend.entity.Organization;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrganizationRepository extends JpaRepository<Organization, UUID> {

  Optional<Organization> findByName(String name);

  Optional<Organization> findByLogin(String login);
}
