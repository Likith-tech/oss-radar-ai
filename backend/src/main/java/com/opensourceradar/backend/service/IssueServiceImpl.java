package com.opensourceradar.backend.service;

import com.opensourceradar.backend.dto.issue.IssueCreateRequest;
import com.opensourceradar.backend.dto.issue.IssueResponse;
import com.opensourceradar.backend.dto.issue.IssueUpdateRequest;
import com.opensourceradar.backend.entity.Issue;
import com.opensourceradar.backend.exception.IssueNotFoundException;
import com.opensourceradar.backend.exception.RepositoryNotFoundException;
import com.opensourceradar.backend.mapper.IssueMapper;
import com.opensourceradar.backend.repository.IssueRepository;
import com.opensourceradar.backend.repository.RepositoryRepository;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class IssueServiceImpl implements IssueService {

  private final IssueRepository issueRepository;
  private final RepositoryRepository repositoryRepository;
  private final IssueMapper issueMapper;

  @Override
  public IssueResponse createIssue(IssueCreateRequest request) {
    Issue issue = issueMapper.toEntity(request);
    issue.setRepository(
        repositoryRepository
            .findById(request.repositoryId())
            .orElseThrow(() -> new RepositoryNotFoundException(request.repositoryId())));
    return issueMapper.toResponse(issueRepository.save(issue));
  }

  @Override
  public IssueResponse updateIssue(UUID id, IssueUpdateRequest request) {
    Issue issue = issueRepository.findById(id).orElseThrow(() -> new IssueNotFoundException(id));
    issueMapper.updateEntityFromDto(request, issue);
    return issueMapper.toResponse(issueRepository.save(issue));
  }

  @Override
  @Transactional(readOnly = true)
  public IssueResponse getIssue(UUID id) {
    return issueMapper.toResponse(
        issueRepository.findById(id).orElseThrow(() -> new IssueNotFoundException(id)));
  }

  @Override
  @Transactional(readOnly = true)
  public List<IssueResponse> getIssuesByRepository(UUID repositoryId) {
    return issueRepository.findAll().stream()
        .filter(
            issue ->
                issue.getRepository() != null && issue.getRepository().getId().equals(repositoryId))
        .map(issueMapper::toResponse)
        .toList();
  }

  @Override
  @Transactional(readOnly = true)
  public Page<IssueResponse> getAllIssues(Pageable pageable) {
    return issueRepository.findAll(pageable).map(issueMapper::toResponse);
  }

  @Override
  @Transactional(readOnly = true)
  public Page<IssueResponse> searchIssues(String query, Pageable pageable) {
    return issueRepository
        .findByTitleContainingIgnoreCase(query, pageable)
        .map(issueMapper::toResponse);
  }

  @Override
  public void deleteIssue(UUID id) {
    if (!issueRepository.existsById(id)) {
      throw new IssueNotFoundException(id);
    }
    issueRepository.deleteById(id);
  }
}
