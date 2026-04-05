package com.ecommerce.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "app.jwt")
public class JwtProperties {

  /** HS256 secret (plain string; must be long enough for HMAC-SHA256). */
  private String secret = "ChangeMe";

  private long expirationMs = 86400000L;
}
