package com.opensourceradar.backend.service;

import com.opensourceradar.backend.dto.language.LanguageCreateRequest;
import com.opensourceradar.backend.dto.language.LanguageResponse;
import com.opensourceradar.backend.dto.language.LanguageUpdateRequest;
import java.util.List;
import java.util.UUID;

public interface LanguageService {

  LanguageResponse createLanguage(LanguageCreateRequest request);

  LanguageResponse updateLanguage(UUID id, LanguageUpdateRequest request);

  LanguageResponse getLanguage(UUID id);

  List<LanguageResponse> getAllLanguages();

  void deleteLanguage(UUID id);
}
