package com.ecommerce.security;

import com.ecommerce.entity.User;
import com.ecommerce.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtils {

  private SecurityUtils() {}

  public static User currentUser() {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    if (auth == null || !auth.isAuthenticated() || !(auth.getPrincipal() instanceof User)) {
      throw new ApiException(HttpStatus.UNAUTHORIZED, "Authentication required");
    }
    return (User) auth.getPrincipal();
  }
}
