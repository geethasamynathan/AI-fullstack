package com.ecommerce.dto;

import java.math.BigDecimal;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class CartItemDto {
  Long id;
  Long productId;
  String productName;
  String imageUrl;
  BigDecimal unitPrice;
  Integer quantity;
  BigDecimal lineTotal;
}
