package com.ecommerce.service;

import com.ecommerce.dto.OrderDto;
import com.ecommerce.entity.CustomerOrder;
import com.ecommerce.entity.Payment;
import com.ecommerce.entity.User;
import com.ecommerce.exception.ApiException;
import com.ecommerce.repository.CustomerOrderRepository;
import com.ecommerce.repository.PaymentRepository;
import com.ecommerce.security.SecurityUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderQueryService {

  private final CustomerOrderRepository orderRepository;
  private final PaymentRepository paymentRepository;
  private final DtoMapper dtoMapper;

  public OrderQueryService(
      CustomerOrderRepository orderRepository,
      PaymentRepository paymentRepository,
      DtoMapper dtoMapper) {
    this.orderRepository = orderRepository;
    this.paymentRepository = paymentRepository;
    this.dtoMapper = dtoMapper;
  }

  @Transactional(readOnly = true)
  public Page<OrderDto> myOrders(Pageable pageable) {
    User user = SecurityUtils.currentUser();
    return orderRepository
        .findByUserOrderByCreatedAtDesc(user, pageable)
        .map(
            o -> {
              Payment pay = paymentRepository.findByOrder_Id(o.getId()).orElse(null);
              return dtoMapper.toOrderDto(o, pay);
            });
  }

  @Transactional(readOnly = true)
  public OrderDto myOrder(Long id) {
    User user = SecurityUtils.currentUser();
    CustomerOrder o =
        orderRepository
            .findByIdAndUser(id, user)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Order not found"));
    Payment pay = paymentRepository.findByOrder_Id(o.getId()).orElse(null);
    return dtoMapper.toOrderDto(o, pay);
  }

  @Transactional(readOnly = true)
  public Page<OrderDto> adminList(Pageable pageable) {
    return orderRepository
        .findAll(pageable)
        .map(
            o -> {
              Payment pay = paymentRepository.findByOrder_Id(o.getId()).orElse(null);
              return dtoMapper.toOrderDto(o, pay);
            });
  }

  @Transactional(readOnly = true)
  public OrderDto adminGet(Long id) {
    CustomerOrder o =
        orderRepository
            .findWithDetailsById(id)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Order not found"));
    Payment pay = paymentRepository.findByOrder_Id(o.getId()).orElse(null);
    return dtoMapper.toOrderDto(o, pay);
  }
}
