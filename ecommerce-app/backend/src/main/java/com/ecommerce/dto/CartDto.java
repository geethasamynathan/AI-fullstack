package com.ecommerce.dto;

import java.math.BigDecimal;
import java.util.List;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class CartDto {
  Long cartId;
  List<CartItemDto> items;
  BigDecimal subtotal;
  Integer itemCount;
}
