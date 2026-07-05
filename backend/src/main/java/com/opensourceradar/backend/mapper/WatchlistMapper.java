package com.opensourceradar.backend.mapper;

import com.opensourceradar.backend.dto.watchlist.WatchlistResponse;
import com.opensourceradar.backend.entity.Watchlist;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = RepositoryMapper.class)
public interface WatchlistMapper {

  WatchlistResponse toResponse(Watchlist watchlist);
}
