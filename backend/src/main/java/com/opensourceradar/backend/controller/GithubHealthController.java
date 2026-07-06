package com.opensourceradar.backend.controller;

import com.opensourceradar.backend.common.ApiResponse;
import com.opensourceradar.backend.common.AppConstants;
import com.opensourceradar.backend.dto.health.GithubHealthResponse;
import com.opensourceradar.backend.github.client.GithubRestClient;
import com.opensourceradar.backend.github.config.GithubProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping(AppConstants.API_BASE_PATH + "/health")
@RequiredArgsConstructor
public class GithubHealthController {

  private final GithubRestClient githubRestClient;
  private final GithubProperties githubProperties;

  @GetMapping("/github")
  public Mono<ApiResponse<GithubHealthResponse>> getGithubHealth() {
    return githubRestClient
        .getRateLimit()
        .map(
            response -> {
              int remaining = response.resources().core().remaining();
              int limit = response.resources().core().limit();
              long reset = response.resources().core().reset();
              String status =
                  remaining >= githubProperties.getRateLimit().getMinRemainingThreshold()
                      ? "UP"
                      : remaining > 0 ? "DEGRADED" : "DOWN";
              return ApiResponse.ok(new GithubHealthResponse(status, remaining, limit, reset));
            })
        .onErrorReturn(ApiResponse.failure("Unable to reach GitHub API"));
  }
}
