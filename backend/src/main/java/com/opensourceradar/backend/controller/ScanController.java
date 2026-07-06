package com.opensourceradar.backend.controller;

import com.opensourceradar.backend.common.ApiResponse;
import com.opensourceradar.backend.common.AppConstants;
import com.opensourceradar.backend.github.service.GithubCrawlerOrchestrator;
import com.opensourceradar.backend.service.CrawlerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Scans run in the background and respond with 202 Accepted immediately rather than blocking the
 * request for the full crawl duration; check {@code GET /repositories} or {@code GET /metrics}
 * afterward to see results land.
 */
@RestController
@RequestMapping(AppConstants.API_BASE_PATH + "/scan")
@Slf4j
@RequiredArgsConstructor
public class ScanController {

  private final GithubCrawlerOrchestrator crawlerOrchestrator;
  private final CrawlerService crawlerService;

  @PostMapping("/repository")
  public ResponseEntity<ApiResponse<String>> scanRepository(
      @RequestParam String owner, @RequestParam String repo) {
    crawlerOrchestrator
        .scanRepository(owner, repo)
        .subscribe(
            r -> log.info("Scan complete for {}", r.getFullName()),
            e -> log.error("Scan failed for {}/{}: {}", owner, repo, e.getMessage()));
    return ResponseEntity.status(HttpStatus.ACCEPTED)
        .body(ApiResponse.ok("Scan started for " + owner + "/" + repo));
  }

  @PostMapping("/organization")
  public ResponseEntity<ApiResponse<String>> scanOrganization(@RequestParam String org) {
    crawlerOrchestrator
        .scanOrganization(org)
        .subscribe(
            r -> log.info("Scan complete for {}", r.getFullName()),
            e -> log.error("Scan failed for org {}: {}", org, e.getMessage()));
    return ResponseEntity.status(HttpStatus.ACCEPTED)
        .body(ApiResponse.ok("Scan started for organization " + org));
  }

  @PostMapping("/github-user")
  public ResponseEntity<ApiResponse<String>> scanGithubUser(@RequestParam String username) {
    crawlerOrchestrator
        .scanGithubUser(username)
        .subscribe(
            r -> log.info("Scan complete for {}", r.getFullName()),
            e -> log.error("Scan failed for user {}: {}", username, e.getMessage()));
    return ResponseEntity.status(HttpStatus.ACCEPTED)
        .body(ApiResponse.ok("Scan started for GitHub user " + username));
  }

  @PostMapping("/all")
  public ResponseEntity<ApiResponse<String>> scanAll() {
    crawlerService.crawlAllActiveSources();
    return ResponseEntity.status(HttpStatus.ACCEPTED)
        .body(ApiResponse.ok("Full scan of all tracked repositories started"));
  }
}
