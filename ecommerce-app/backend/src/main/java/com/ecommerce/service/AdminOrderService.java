package com.ecommerce.service;

import com.ecommerce.dto.OrderDto;
import com.ecommerce.dto.UpdateOrderStatusRequest;
import com.ecommerce.entity.CustomerOrder;
import com.ecommerce.entity.Payment;
import com.ecommerce.entity.User;
import com.ecommerce.exception.ApiException;
import com.ecommerce.repository.CustomerOrderRepository;
import com.ecommerce.repository.PaymentRepository;
import com.ecommerce.security.SecurityUtils;
import java.time.Instant;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminOrderService {

  private final CustomerOrderRepository orderRepository;
  private final PaymentRepository paymentRepository;
  private final DtoMapper dtoMapper;

  public AdminOrderService(
      CustomerOrderRepository orderRepository,
      PaymentRepository paymentRepository,
      DtoMapper dtoMapper) {
    this.orderRepository = orderRepository;
    this.paymentRepository = paymentRepository;
    this.dtoMapper = dtoMapper;
  }

  @Transactional
  public OrderDto updateStatus(Long orderId, UpdateOrderStatusRequest req) {
    User admin = SecurityUtils.currentUser();
    CustomerOrder o =
        orderRepository
            .findById(orderId)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Order not found"));
    o.setStatus(req.getStatus());
    o.setUpdatedBy(admin);
    o.setUpdatedAt(Instant.now());
    orderRepository.save(o);

    Payment pay = paymentRepository.findByOrder_Id(o.getId()).orElse(null);
    return dtoMapper.toOrderDto(o, pay);
  }
}
