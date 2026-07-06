package com.opensourceradar.backend.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.opensourceradar.backend.entity.Repository;
import com.opensourceradar.backend.entity.Source;
import com.opensourceradar.backend.enums.RepositorySource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Exercises the Flyway migration (V1 + V2) and JPA mapping against a real PostgreSQL instance.
 * Requires a working Docker daemon to run — see backend README for local setup. Not executed in
 * this environment (Docker/WSL2 unavailable at the time this was written), but is ready to run once
 * it is.
 */
@SpringBootTest
@Testcontainers
class RepositoryPersistenceIntegrationTest {

  @Container
  static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

  @DynamicPropertySource
  static void configureDatasource(DynamicPropertyRegistry registry) {
    registry.add("spring.datasource.url", postgres::getJdbcUrl);
    registry.add("spring.datasource.username", postgres::getUsername);
    registry.add("spring.datasource.password", postgres::getPassword);
  }

  @Autowired private SourceRepository sourceRepository;

  @Autowired private RepositoryRepository repositoryRepository;

  @Test
  void flywayMigrationAppliesAndRepositoryCanPersist() {
    Source source =
        sourceRepository.save(
            Source.builder().name("GitHub").type(RepositorySource.GITHUB).active(true).build());

    Repository repository =
        repositoryRepository.save(
            Repository.builder()
                .name("radar")
                .fullName("acme/radar")
                .source(source)
                .stars(10)
                .forks(2)
                .archived(false)
                .openIssuesCount(0)
                .watchersCount(0)
                .subscribersCount(0)
                .build());

    assertThat(repository.getId()).isNotNull();
    assertThat(repositoryRepository.findByFullName("acme/radar")).isPresent();
  }
}
