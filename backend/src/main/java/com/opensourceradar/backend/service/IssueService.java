package com.opensourceradar.backend.service;

import com.opensourceradar.backend.dto.issue.IssueCreateRequest;
import com.opensourceradar.backend.dto.issue.IssueResponse;
import com.opensourceradar.backend.dto.issue.IssueUpdateRequest;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IssueService {

  IssueResponse createIssue(IssueCreateRequest request);

  IssueResponse updateIssue(UUID id, IssueUpdateRequest request);

  IssueResponse getIssue(UUID id);

  List<IssueResponse> getIssuesByRepository(UUID repositoryId);

  Page<IssueResponse> getAllIssues(Pageable pageable);

  Page<IssueResponse> searchIssues(String query, Pageable pageable);

  void deleteIssue(UUID id);
}
