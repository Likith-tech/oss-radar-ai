package com.opensourceradar.backend.service;

import com.opensourceradar.backend.dto.bounty.BountyCreateRequest;
import com.opensourceradar.backend.dto.bounty.BountyResponse;
import com.opensourceradar.backend.dto.bounty.BountyUpdateRequest;
import com.opensourceradar.backend.entity.Bounty;
import com.opensourceradar.backend.entity.Issue;
import com.opensourceradar.backend.entity.Source;
import com.opensourceradar.backend.entity.User;
import com.opensourceradar.backend.enums.BountyStatus;
import com.opensourceradar.backend.exception.BountyNotFoundException;
import com.opensourceradar.backend.exception.ResourceNotFoundException;
import com.opensourceradar.backend.exception.UserNotFoundException;
import com.opensourceradar.backend.mapper.BountyMapper;
import com.opensourceradar.backend.repository.BountyRepository;
import com.opensourceradar.backend.repository.IssueRepository;
import com.opensourceradar.backend.repository.SourceRepository;
import com.opensourceradar.backend.repository.UserRepository;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class BountyServiceImpl implements BountyService {

  private final BountyRepository bountyRepository;
  private final IssueRepository issueRepository;
  private final SourceRepository sourceRepository;
  private final UserRepository userRepository;
  private final BountyMapper bountyMapper;

  @Override
  public BountyResponse createBounty(BountyCreateRequest request) {
    Bounty bounty = bountyMapper.toEntity(request);
    if (request.issueId() != null) {
      Issue issue =
          issueRepository
              .findById(request.issueId())
              .orElseThrow(
                  () -> new ResourceNotFoundException("Issue not found: " + request.issueId()));
      bounty.setIssue(issue);
    }
    Source source =
        sourceRepository
            .findById(request.sourceId())
            .orElseThrow(
                () -> new ResourceNotFoundException("Source not found: " + request.sourceId()));
    bounty.setSource(source);
    bounty.setStatus(BountyStatus.OPEN);
    return bountyMapper.toResponse(bountyRepository.save(bounty));
  }

  @Override
  public BountyResponse updateBounty(UUID id, BountyUpdateRequest request) {
    Bounty bounty =
        bountyRepository.findById(id).orElseThrow(() -> new BountyNotFoundException(id));
    bountyMapper.updateEntityFromDto(request, bounty);
    if (request.claimedByUserId() != null) {
      bounty.setClaimedBy(
          userRepository
              .findById(request.claimedByUserId())
              .orElseThrow(() -> new UserNotFoundException(request.claimedByUserId())));
    }
    return bountyMapper.toResponse(bountyRepository.save(bounty));
  }

  @Override
  @Transactional(readOnly = true)
  public BountyResponse getBounty(UUID id) {
    return bountyMapper.toResponse(
        bountyRepository.findById(id).orElseThrow(() -> new BountyNotFoundException(id)));
  }

  @Override
  @Transactional(readOnly = true)
  public List<BountyResponse> getAllBounties() {
    return bountyRepository.findAll().stream().map(bountyMapper::toResponse).toList();
  }

  @Override
  public BountyResponse claimBounty(UUID bountyId, UUID userId) {
    Bounty bounty =
        bountyRepository
            .findById(bountyId)
            .orElseThrow(() -> new BountyNotFoundException(bountyId));
    User user =
        userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException(userId));
    bounty.setClaimedBy(user);
    bounty.setStatus(BountyStatus.CLAIMED);
    return bountyMapper.toResponse(bountyRepository.save(bounty));
  }

  @Override
  public void deleteBounty(UUID id) {
    if (!bountyRepository.existsById(id)) {
      throw new BountyNotFoundException(id);
    }
    bountyRepository.deleteById(id);
  }
}
