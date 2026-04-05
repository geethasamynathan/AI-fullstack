package com.ecommerce.service;

import com.ecommerce.dto.CartDto;
import com.ecommerce.dto.CartItemDto;
import com.ecommerce.dto.CategoryDto;
import com.ecommerce.dto.OrderDto;
import com.ecommerce.dto.OrderItemDto;
import com.ecommerce.dto.PaymentDto;
import com.ecommerce.dto.ProductDto;
import com.ecommerce.dto.UserSummaryDto;
import com.ecommerce.entity.Cart;
import com.ecommerce.entity.CartItem;
import com.ecommerce.entity.Category;
import com.ecommerce.entity.CustomerOrder;
import com.ecommerce.entity.OrderItem;
import com.ecommerce.entity.Payment;
import com.ecommerce.entity.Product;
import com.ecommerce.entity.User;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class DtoMapper {

  public CategoryDto toCategoryDto(Category c) {
    return CategoryDto.builder()
        .id(c.getId())
        .name(c.getName())
        .slug(c.getSlug())
        .description(c.getDescription())
        .status(c.getStatus())
        .build();
  }

  public ProductDto toProductDto(Product p) {
    return ProductDto.builder()
        .id(p.getId())
        .categoryId(p.getCategory().getId())
        .categoryName(p.getCategory().getName())
        .name(p.getName())
        .slug(p.getSlug())
        .description(p.getDescription())
        .price(p.getPrice())
        .stockQuantity(p.getStockQuantity())
        .sku(p.getSku())
        .imageUrl(p.getImageUrl())
        .status(p.getStatus())
        .build();
  }

  public CartDto toCartDto(Cart cart) {
    List<CartItemDto> items =
        cart.getItems().stream().map(this::toCartItemDto).toList();
    BigDecimal subtotal =
        items.stream()
            .map(CartItemDto::getLineTotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    int count = items.stream().mapToInt(CartItemDto::getQuantity).sum();
    return CartDto.builder()
        .cartId(cart.getId())
        .items(items)
        .subtotal(subtotal)
        .itemCount(count)
        .build();
  }

  public CartItemDto toCartItemDto(CartItem ci) {
    BigDecimal line = ci.getUnitPrice().multiply(BigDecimal.valueOf(ci.getQuantity()));
    return CartItemDto.builder()
        .id(ci.getId())
        .productId(ci.getProduct().getId())
        .productName(ci.getProduct().getName())
        .imageUrl(ci.getProduct().getImageUrl())
        .unitPrice(ci.getUnitPrice())
        .quantity(ci.getQuantity())
        .lineTotal(line)
        .build();
  }

  public OrderDto toOrderDto(CustomerOrder o, Payment payment) {
    List<OrderItemDto> items =
        o.getItems().stream().map(this::toOrderItemDto).toList();
    return OrderDto.builder()
        .id(o.getId())
        .orderNumber(o.getOrderNumber())
        .status(o.getStatus())
        .subtotal(o.getSubtotal())
        .taxAmount(o.getTaxAmount())
        .shippingAmount(o.getShippingAmount())
        .totalAmount(o.getTotalAmount())
        .shippingName(o.getShippingName())
        .shippingLine1(o.getShippingLine1())
        .shippingLine2(o.getShippingLine2())
        .shippingCity(o.getShippingCity())
        .shippingState(o.getShippingState())
        .shippingPostalCode(o.getShippingPostalCode())
        .shippingCountry(o.getShippingCountry())
        .createdAt(o.getCreatedAt())
        .items(items)
        .payment(payment != null ? toPaymentDto(payment) : null)
        .build();
  }

  public OrderItemDto toOrderItemDto(OrderItem i) {
    return OrderItemDto.builder()
        .id(i.getId())
        .productId(i.getProduct() != null ? i.getProduct().getId() : null)
        .productName(i.getProductName())
        .quantity(i.getQuantity())
        .unitPrice(i.getUnitPrice())
        .lineTotal(i.getLineTotal())
        .build();
  }

  public PaymentDto toPaymentDto(Payment p) {
    return PaymentDto.builder()
        .id(p.getId())
        .paymentMethod(p.getPaymentMethod())
        .status(p.getStatus())
        .amount(p.getAmount())
        .currency(p.getCurrency())
        .transactionReference(p.getTransactionReference())
        .cardLastFour(p.getCardLastFour())
        .cardBrand(p.getCardBrand())
        .paidAt(p.getPaidAt())
        .build();
  }

  public UserSummaryDto toUserSummary(User u) {
    return UserSummaryDto.builder()
        .id(u.getId())
        .email(u.getEmail())
        .firstName(u.getFirstName())
        .lastName(u.getLastName())
        .phone(u.getPhone())
        .role(u.getRole())
        .status(u.getStatus())
        .build();
  }
}
