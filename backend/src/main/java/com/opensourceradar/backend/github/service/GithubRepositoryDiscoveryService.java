package com.opensourceradar.backend.github.service;

import com.opensourceradar.backend.entity.Language;
import com.opensourceradar.backend.entity.Organization;
import com.opensourceradar.backend.entity.Repository;
import com.opensourceradar.backend.entity.Source;
import com.opensourceradar.backend.enums.RepositorySource;
import com.opensourceradar.backend.github.client.GithubRestClient;
import com.opensourceradar.backend.github.config.GithubProperties;
import com.opensourceradar.backend.github.dto.GithubOwnerDto;
import com.opensourceradar.backend.github.dto.GithubRepoDto;
import com.opensourceradar.backend.github.mapper.GithubRepositoryEntityMapper;
import com.opensourceradar.backend.repository.LanguageRepository;
import com.opensourceradar.backend.repository.OrganizationRepository;
import com.opensourceradar.backend.repository.RepositoryRepository;
import com.opensourceradar.backend.repository.SourceRepository;
import java.time.Instant;
import java.util.ArrayList;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Scheduler;

/**
 * Discovers repository/organization/language metadata from GitHub and upserts it. Each
 * repository.save() is transactional on its own (standard Spring Data JPA behavior); the handful of
 * find-or-create reads/writes here aren't wrapped in one larger transaction because the
 * reactive-to-blocking JDBC bridge (subscribeOn(githubDbWriteScheduler)) doesn't compose with
 * thread-bound @Transactional. Worst case under concurrent first-time scans of the same
 * org/language is a unique-constraint violation, not silently corrupted data.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class GithubRepositoryDiscoveryService {

  /**
   * See ISSUE_PERSIST_CONCURRENCY in GithubIssueScannerService — same connection-pool constraint.
   */
  private static final int REPO_PERSIST_CONCURRENCY = 4;

  private final GithubRestClient githubRestClient;
  private final GithubRepositoryEntityMapper repositoryEntityMapper;
  private final RepositoryRepository repositoryRepository;
  private final OrganizationRepository organizationRepository;
  private final LanguageRepository languageRepository;
  private final SourceRepository sourceRepository;
  private final GithubProperties properties;
  private final Scheduler githubDbWriteScheduler;

  public Mono<Repository> discoverRepository(String owner, String repoName) {
    return githubRestClient
        .getRepository(owner, repoName)
        .flatMap(
            dto ->
                Mono.fromCallable(() -> persistRepository(dto))
                    .subscribeOn(githubDbWriteScheduler));
  }

  public Flux<Repository> discoverOrganizationRepositories(String org) {
    Flux<GithubRepoDto> repos =
        GithubScanLimiter.capWithWarning(
            githubRestClient.listOrganizationRepositories(org),
            properties.getLimits().getMaxRepositoriesPerDiscovery(),
            "Repository discovery for org " + org);

    return repos.flatMap(
        dto -> Mono.fromCallable(() -> persistRepository(dto)).subscribeOn(githubDbWriteScheduler),
        REPO_PERSIST_CONCURRENCY);
  }

  public Flux<Repository> discoverUserRepositories(String username) {
    Flux<GithubRepoDto> repos =
        GithubScanLimiter.capWithWarning(
            githubRestClient.listUserRepositories(username),
            properties.getLimits().getMaxRepositoriesPerDiscovery(),
            "Repository discovery for user " + username);

    return repos.flatMap(
        dto -> Mono.fromCallable(() -> persistRepository(dto)).subscribeOn(githubDbWriteScheduler),
        REPO_PERSIST_CONCURRENCY);
  }

  private Repository persistRepository(GithubRepoDto dto) {
    Source githubSource = resolveGithubSource();
    Organization organization = resolveOrganization(dto.owner());
    Language language = resolveLanguage(dto.language());

    Repository repository = repositoryRepository.findByFullName(dto.fullName()).orElse(null);
    if (repository == null) {
      repository = repositoryEntityMapper.toEntity(dto);
    } else {
      repositoryEntityMapper.updateEntityFromDto(dto, repository);
      if (dto.topics() != null) {
        repository.setTopics(new ArrayList<>(dto.topics()));
      }
    }
    repository.setOrganization(organization);
    repository.setSource(githubSource);
    repository.setPrimaryLanguage(language);
    repository.setLastScannedAt(Instant.now());

    Repository saved = repositoryRepository.save(repository);
    log.info("Discovered repository {} (id={})", dto.fullName(), saved.getId());
    return saved;
  }

  private Source resolveGithubSource() {
    return sourceRepository.findByType(RepositorySource.GITHUB).stream()
        .findFirst()
        .orElseGet(
            () ->
                sourceRepository.save(
                    Source.builder()
                        .name("GitHub")
                        .type(RepositorySource.GITHUB)
                        .baseUrl("https://github.com")
                        .apiBaseUrl("https://api.github.com")
                        .active(true)
                        .build()));
  }

  private Organization resolveOrganization(GithubOwnerDto owner) {
    if (owner == null || !"Organization".equalsIgnoreCase(owner.type())) {
      return null;
    }
    return organizationRepository
        .findByLogin(owner.login())
        .orElseGet(
            () ->
                organizationRepository.save(
                    Organization.builder()
                        .name(owner.login())
                        .login(owner.login())
                        .avatarUrl(owner.avatarUrl())
                        .url(owner.htmlUrl())
                        .build()));
  }

  private Language resolveLanguage(String languageName) {
    if (languageName == null || languageName.isBlank()) {
      return null;
    }
    return languageRepository
        .findByName(languageName)
        .orElseGet(() -> languageRepository.save(Language.builder().name(languageName).build()));
  }
}
