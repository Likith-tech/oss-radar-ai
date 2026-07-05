package com.opensourceradar.backend.mapper;

import com.opensourceradar.backend.dto.savedissue.SavedIssueResponse;
import com.opensourceradar.backend.entity.SavedIssue;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = IssueMapper.class)
public interface SavedIssueMapper {

  SavedIssueResponse toResponse(SavedIssue savedIssue);
}
