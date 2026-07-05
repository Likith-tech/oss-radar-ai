package com.opensourceradar.backend.repository;

import com.opensourceradar.backend.entity.Watchlist;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WatchlistRepository extends JpaRepository<Watchlist, UUID> {

  List<Watchlist> findByUserId(UUID userId);

  Optional<Watchlist> findByUserIdAndRepositoryId(UUID userId, UUID repositoryId);
}
