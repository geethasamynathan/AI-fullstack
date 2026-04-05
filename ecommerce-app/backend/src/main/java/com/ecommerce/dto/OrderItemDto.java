package com.ecommerce.dto;

import java.math.BigDecimal;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class OrderItemDto {
  Long id;
  Long productId;
  String productName;
  Integer quantity;
  BigDecimal unitPrice;
  BigDecimal lineTotal;
}
