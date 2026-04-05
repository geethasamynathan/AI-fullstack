package com.ecommerce.controller;

import com.ecommerce.dto.OrderDto;
import com.ecommerce.dto.UpdateOrderStatusRequest;
import com.ecommerce.service.AdminOrderService;
import com.ecommerce.service.OrderQueryService;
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
@RequestMapping("/api/admin/orders")
public class AdminOrderController {

  private final OrderQueryService orderQueryService;
  private final AdminOrderService adminOrderService;

  public AdminOrderController(
      OrderQueryService orderQueryService, AdminOrderService adminOrderService) {
    this.orderQueryService = orderQueryService;
    this.adminOrderService = adminOrderService;
  }

  @GetMapping
  public Page<OrderDto> list(
      @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
    Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
    return orderQueryService.adminList(pageable);
  }

  @GetMapping("/{id}")
  public OrderDto get(@PathVariable Long id) {
    return orderQueryService.adminGet(id);
  }

  @PatchMapping("/{id}/status")
  public OrderDto updateStatus(
      @PathVariable Long id, @Valid @RequestBody UpdateOrderStatusRequest request) {
    return adminOrderService.updateStatus(id, request);
  }
}
