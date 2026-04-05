package com.ecommerce.dto;

import com.ecommerce.entity.CategoryStatus;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdminCategoryRequest {

  @NotBlank private String name;

  @NotBlank private String slug;

  private String description;

  private CategoryStatus status = CategoryStatus.ACTIVE;
}
