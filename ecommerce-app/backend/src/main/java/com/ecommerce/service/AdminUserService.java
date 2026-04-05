package com.ecommerce.service;

import com.ecommerce.dto.UpdateUserStatusRequest;
import com.ecommerce.dto.UserSummaryDto;
import com.ecommerce.entity.User;
import com.ecommerce.entity.UserRole;
import com.ecommerce.exception.ApiException;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.security.SecurityUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminUserService {

  private final UserRepository userRepository;
  private final DtoMapper dtoMapper;

  public AdminUserService(UserRepository userRepository, DtoMapper dtoMapper) {
    this.userRepository = userRepository;
    this.dtoMapper = dtoMapper;
  }

  @Transactional(readOnly = true)
  public Page<UserSummaryDto> listCustomers(Pageable pageable) {
    return userRepository.findByRole(UserRole.CUSTOMER, pageable).map(dtoMapper::toUserSummary);
  }

  @Transactional
  public UserSummaryDto updateStatus(Long userId, UpdateUserStatusRequest req) {
    SecurityUtils.currentUser();
    User u =
        userRepository
            .findById(userId)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
    if (u.getRole() == UserRole.ADMIN) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "Cannot change admin status here");
    }
    u.setStatus(req.getStatus());
    u = userRepository.save(u);
    return dtoMapper.toUserSummary(u);
  }
}
