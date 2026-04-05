package com.ecommerce.dto;

import com.ecommerce.entity.UserRole;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class AuthResponse {
  String accessToken;
  String tokenType;
  Long userId;
  String email;
  UserRole role;
  String firstName;
  String lastName;
}
