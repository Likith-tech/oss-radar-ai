package com.opensourceradar.backend.controller;

import com.opensourceradar.backend.common.ApiResponse;
import com.opensourceradar.backend.common.AppConstants;
import com.opensourceradar.backend.dto.issue.IssueResponse;
import com.opensourceradar.backend.service.IssueService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(AppConstants.API_BASE_PATH + "/issues")
@RequiredArgsConstructor
public class IssueController {

  private final IssueService issueService;

  @GetMapping
  public ApiResponse<Page<IssueResponse>> getAllIssues(
      @PageableDefault(size = AppConstants.DEFAULT_PAGE_SIZE) Pageable pageable) {
    return ApiResponse.ok(issueService.getAllIssues(pageable));
  }

  @GetMapping("/search")
  public ApiResponse<Page<IssueResponse>> searchIssues(
      @RequestParam("q") String query,
      @PageableDefault(size = AppConstants.DEFAULT_PAGE_SIZE) Pageable pageable) {
    return ApiResponse.ok(issueService.searchIssues(query, pageable));
  }
}
