package com.ecommerce.dto;

import com.ecommerce.entity.UserStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateUserStatusRequest {

  @NotNull private UserStatus status;
}
