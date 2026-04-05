package com.ecommerce.dto;

import com.ecommerce.entity.ProductStatus;
import java.math.BigDecimal;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class ProductDto {
  Long id;
  Long categoryId;
  String categoryName;
  String name;
  String slug;
  String description;
  BigDecimal price;
  Integer stockQuantity;
  String sku;
  String imageUrl;
  ProductStatus status;
}
