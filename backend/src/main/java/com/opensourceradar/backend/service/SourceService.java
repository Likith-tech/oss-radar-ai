package com.opensourceradar.backend.service;

import com.opensourceradar.backend.dto.source.SourceCreateRequest;
import com.opensourceradar.backend.dto.source.SourceResponse;
import com.opensourceradar.backend.dto.source.SourceUpdateRequest;
import java.util.List;
import java.util.UUID;

public interface SourceService {

  SourceResponse createSource(SourceCreateRequest request);

  SourceResponse updateSource(UUID id, SourceUpdateRequest request);

  SourceResponse getSource(UUID id);

  List<SourceResponse> getAllSources();

  void deleteSource(UUID id);
}
