package com.opensourceradar.backend.service;

import com.opensourceradar.backend.dto.user.UserCreateRequest;
import com.opensourceradar.backend.dto.user.UserResponse;
import com.opensourceradar.backend.dto.user.UserUpdateRequest;
import com.opensourceradar.backend.entity.User;
import com.opensourceradar.backend.exception.EmailAlreadyExistsException;
import com.opensourceradar.backend.exception.UserNotFoundException;
import com.opensourceradar.backend.mapper.UserMapper;
import com.opensourceradar.backend.repository.UserRepository;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {

  private final UserRepository userRepository;
  private final UserMapper userMapper;
  private final PasswordEncoder passwordEncoder;

  @Override
  public UserResponse createUser(UserCreateRequest request) {
    if (userRepository.existsByEmail(request.email())) {
      throw new EmailAlreadyExistsException(request.email());
    }
    User user = userMapper.toEntity(request);
    user.setPasswordHash(passwordEncoder.encode(request.password()));
    user.setActive(true);
    return userMapper.toResponse(userRepository.save(user));
  }

  @Override
  public UserResponse updateUser(UUID id, UserUpdateRequest request) {
    User user = userRepository.findById(id).orElseThrow(() -> new UserNotFoundException(id));
    userMapper.updateEntityFromDto(request, user);
    return userMapper.toResponse(userRepository.save(user));
  }

  @Override
  @Transactional(readOnly = true)
  public UserResponse getUser(UUID id) {
    return userMapper.toResponse(
        userRepository.findById(id).orElseThrow(() -> new UserNotFoundException(id)));
  }

  @Override
  @Transactional(readOnly = true)
  public List<UserResponse> getAllUsers() {
    return userRepository.findAll().stream().map(userMapper::toResponse).toList();
  }

  @Override
  public void deleteUser(UUID id) {
    if (!userRepository.existsById(id)) {
      throw new UserNotFoundException(id);
    }
    userRepository.deleteById(id);
  }
}
