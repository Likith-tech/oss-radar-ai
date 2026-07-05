package com.opensourceradar.backend.service;

import com.opensourceradar.backend.dto.label.LabelCreateRequest;
import com.opensourceradar.backend.dto.label.LabelResponse;
import com.opensourceradar.backend.dto.label.LabelUpdateRequest;
import java.util.List;
import java.util.UUID;

public interface LabelService {

  LabelResponse createLabel(LabelCreateRequest request);

  LabelResponse updateLabel(UUID id, LabelUpdateRequest request);

  LabelResponse getLabel(UUID id);

  List<LabelResponse> getAllLabels();

  void deleteLabel(UUID id);
}
