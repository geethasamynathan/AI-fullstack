package com.ecommerce.dto;

import com.ecommerce.entity.PaymentMethod;
import com.ecommerce.entity.PaymentStatus;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class PaymentDto {
  Long id;
  PaymentMethod paymentMethod;
  PaymentStatus status;
  BigDecimal amount;
  String currency;
  String transactionReference;
  String cardLastFour;
  String cardBrand;
  Instant paidAt;
}
