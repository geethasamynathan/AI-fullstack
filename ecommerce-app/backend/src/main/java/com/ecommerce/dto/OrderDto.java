package com.ecommerce.dto;

import com.ecommerce.entity.OrderStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class OrderDto {
  Long id;
  String orderNumber;
  OrderStatus status;
  BigDecimal subtotal;
  BigDecimal taxAmount;
  BigDecimal shippingAmount;
  BigDecimal totalAmount;
  String shippingName;
  String shippingLine1;
  String shippingLine2;
  String shippingCity;
  String shippingState;
  String shippingPostalCode;
  String shippingCountry;
  Instant createdAt;
  List<OrderItemDto> items;
  PaymentDto payment;
}
