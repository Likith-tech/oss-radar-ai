package com.opensourceradar.backend.service;

import com.opensourceradar.backend.dto.repository.RepositoryCreateRequest;
import com.opensourceradar.backend.dto.repository.RepositoryResponse;
import com.opensourceradar.backend.dto.repository.RepositoryUpdateRequest;
import com.opensourceradar.backend.entity.Language;
import com.opensourceradar.backend.entity.Organization;
import com.opensourceradar.backend.entity.Repository;
import com.opensourceradar.backend.entity.Source;
import com.opensourceradar.backend.exception.RepositoryNotFoundException;
import com.opensourceradar.backend.exception.ResourceNotFoundException;
import com.opensourceradar.backend.mapper.RepositoryMapper;
import com.opensourceradar.backend.repository.LanguageRepository;
import com.opensourceradar.backend.repository.OrganizationRepository;
import com.opensourceradar.backend.repository.RepositoryRepository;
import com.opensourceradar.backend.repository.SourceRepository;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class RepositoryServiceImpl implements RepositoryService {

  private final RepositoryRepository repositoryRepository;
  private final OrganizationRepository organizationRepository;
  private final SourceRepository sourceRepository;
  private final LanguageRepository languageRepository;
  private final RepositoryMapper repositoryMapper;

  @Override
  public RepositoryResponse createRepository(RepositoryCreateRequest request) {
    Repository repository = repositoryMapper.toEntity(request);
    repository.setOrganization(resolveOrganization(request.organizationId()));
    repository.setSource(resolveSource(request.sourceId()));
    repository.setPrimaryLanguage(resolveLanguage(request.primaryLanguageId()));
    return repositoryMapper.toResponse(repositoryRepository.save(repository));
  }

  @Override
  public RepositoryResponse updateRepository(UUID id, RepositoryUpdateRequest request) {
    Repository repository =
        repositoryRepository.findById(id).orElseThrow(() -> new RepositoryNotFoundException(id));
    repositoryMapper.updateEntityFromDto(request, repository);
    if (request.primaryLanguageId() != null) {
      repository.setPrimaryLanguage(resolveLanguage(request.primaryLanguageId()));
    }
    return repositoryMapper.toResponse(repositoryRepository.save(repository));
  }

  @Override
  @Transactional(readOnly = true)
  public RepositoryResponse getRepository(UUID id) {
    return repositoryMapper.toResponse(
        repositoryRepository.findById(id).orElseThrow(() -> new RepositoryNotFoundException(id)));
  }

  @Override
  @Transactional(readOnly = true)
  public List<RepositoryResponse> getRepositoriesByOrganization(UUID organizationId) {
    return repositoryRepository.findByOrganizationId(organizationId).stream()
        .map(repositoryMapper::toResponse)
        .toList();
  }

  @Override
  @Transactional(readOnly = true)
  public List<RepositoryResponse> getAllRepositories() {
    return repositoryRepository.findAll().stream().map(repositoryMapper::toResponse).toList();
  }

  @Override
  public void deleteRepository(UUID id) {
    if (!repositoryRepository.existsById(id)) {
      throw new RepositoryNotFoundException(id);
    }
    repositoryRepository.deleteById(id);
  }

  private Organization resolveOrganization(UUID organizationId) {
    if (organizationId == null) {
      return null;
    }
    return organizationRepository
        .findById(organizationId)
        .orElseThrow(
            () -> new ResourceNotFoundException("Organization not found: " + organizationId));
  }

  private Source resolveSource(UUID sourceId) {
    return sourceRepository
        .findById(sourceId)
        .orElseThrow(() -> new ResourceNotFoundException("Source not found: " + sourceId));
  }

  private Language resolveLanguage(UUID languageId) {
    if (languageId == null) {
      return null;
    }
    return languageRepository
        .findById(languageId)
        .orElseThrow(() -> new ResourceNotFoundException("Language not found: " + languageId));
  }
}
