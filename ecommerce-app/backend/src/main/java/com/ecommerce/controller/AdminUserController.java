package com.ecommerce.controller;

import com.ecommerce.dto.UpdateUserStatusRequest;
import com.ecommerce.dto.UserSummaryDto;
import com.ecommerce.service.AdminUserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

  private final AdminUserService adminUserService;

  public AdminUserController(AdminUserService adminUserService) {
    this.adminUserService = adminUserService;
  }

  @GetMapping
  public Page<UserSummaryDto> customers(
      @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
    Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
    return adminUserService.listCustomers(pageable);
  }

  @PatchMapping("/{id}/status")
  public UserSummaryDto updateStatus(
      @PathVariable Long id, @Valid @RequestBody UpdateUserStatusRequest request) {
    return adminUserService.updateStatus(id, request);
  }
}
