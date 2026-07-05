package com.opensourceradar.backend.service;

import com.opensourceradar.backend.dto.savedissue.SavedIssueCreateRequest;
import com.opensourceradar.backend.dto.savedissue.SavedIssueResponse;
import java.util.List;
import java.util.UUID;

public interface SavedIssueService {

  SavedIssueResponse saveIssue(UUID userId, SavedIssueCreateRequest request);

  List<SavedIssueResponse> getSavedIssuesForUser(UUID userId);

  void unsaveIssue(UUID userId, UUID issueId);
}
