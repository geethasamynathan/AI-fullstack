package com.ecommerce.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AuthRegisterRequest {

  @NotBlank @Email private String email;

  @NotBlank
  @Size(min = 6, max = 100)
  private String password;

  @NotBlank private String firstName;

  @NotBlank private String lastName;

  private String phone;
}
