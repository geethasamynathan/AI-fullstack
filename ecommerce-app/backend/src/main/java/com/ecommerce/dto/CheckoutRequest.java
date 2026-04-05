package com.ecommerce.dto;

import com.ecommerce.entity.PaymentMethod;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CheckoutRequest {

  @NotBlank private String shippingName;
  @NotBlank private String shippingLine1;
  private String shippingLine2;
  @NotBlank private String shippingCity;
  @NotBlank private String shippingState;
  @NotBlank private String shippingPostalCode;
  @NotBlank private String shippingCountry;

  @NotNull
  @DecimalMin("0.0")
  private BigDecimal taxAmount;

  @NotNull
  @DecimalMin("0.0")
  private BigDecimal shippingAmount;

  @NotNull private PaymentMethod paymentMethod;

  /** Last 4 digits only — never store full PAN. */
  private String cardLastFour;

  private String cardBrand;
}
