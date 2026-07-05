package com.opensourceradar.backend.service;

import java.util.UUID;

/** Orchestrates ingestion runs across configured {@code Source}s. */
public interface CrawlerService {

  void crawlSource(UUID sourceId);

  void crawlAllActiveSources();
}
