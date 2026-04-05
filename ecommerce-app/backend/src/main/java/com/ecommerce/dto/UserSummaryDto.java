package com.ecommerce.dto;

import com.ecommerce.entity.UserRole;
import com.ecommerce.entity.UserStatus;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class UserSummaryDto {
  Long id;
  String email;
  String firstName;
  String lastName;
  String phone;
  UserRole role;
  UserStatus status;
}
