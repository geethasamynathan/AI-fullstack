package com.ecommerce.dto;

import com.ecommerce.entity.ProductStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdminProductRequest {

  @NotNull private Long categoryId;

  @NotBlank private String name;

  @NotBlank private String slug;

  private String description;

  @NotNull
  @DecimalMin("0.0")
  private BigDecimal price;

  @NotNull private Integer stockQuantity;

  private String sku;

  private String imageUrl;

  private ProductStatus status = ProductStatus.ACTIVE;
}
