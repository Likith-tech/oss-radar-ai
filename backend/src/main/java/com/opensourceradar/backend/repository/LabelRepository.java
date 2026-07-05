package com.opensourceradar.backend.repository;

import com.opensourceradar.backend.entity.Label;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LabelRepository extends JpaRepository<Label, UUID> {

  Optional<Label> findByName(String name);
}
