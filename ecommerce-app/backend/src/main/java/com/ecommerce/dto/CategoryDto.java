package com.ecommerce.dto;

import com.ecommerce.entity.CategoryStatus;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class CategoryDto {
  Long id;
  String name;
  String slug;
  String description;
  CategoryStatus status;
}
