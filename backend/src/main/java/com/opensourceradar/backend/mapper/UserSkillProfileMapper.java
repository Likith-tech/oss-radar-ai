package com.opensourceradar.backend.mapper;

import com.opensourceradar.backend.dto.userskillprofile.UserSkillProfileResponse;
import com.opensourceradar.backend.entity.Language;
import com.opensourceradar.backend.entity.UserSkillProfile;
import java.util.List;
import java.util.Set;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * Language/interest-tag resolution against the database happens in the service layer; this only
 * shapes output.
 */
@Mapper(componentModel = "spring")
public interface UserSkillProfileMapper {

  @Mapping(target = "userId", source = "user.id")
  @Mapping(target = "languages", source = "languages", qualifiedByName = "languageNames")
  UserSkillProfileResponse toResponse(UserSkillProfile profile);

  @org.mapstruct.Named("languageNames")
  default List<String> languageNames(Set<Language> languages) {
    return languages == null ? List.of() : languages.stream().map(Language::getName).toList();
  }
}
