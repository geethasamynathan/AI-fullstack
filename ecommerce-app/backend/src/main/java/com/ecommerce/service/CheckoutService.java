package com.ecommerce.service;

import com.ecommerce.dto.CheckoutRequest;
import com.ecommerce.dto.OrderDto;
import com.ecommerce.entity.Cart;
import com.ecommerce.entity.CartItem;
import com.ecommerce.entity.CustomerOrder;
import com.ecommerce.entity.OrderItem;
import com.ecommerce.entity.OrderStatus;
import com.ecommerce.entity.Payment;
import com.ecommerce.entity.PaymentMethod;
import com.ecommerce.entity.PaymentStatus;
import com.ecommerce.entity.Product;
import com.ecommerce.entity.ProductStatus;
import com.ecommerce.entity.User;
import com.ecommerce.exception.ApiException;
import com.ecommerce.repository.CartRepository;
import com.ecommerce.repository.CustomerOrderRepository;
import com.ecommerce.repository.PaymentRepository;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.security.SecurityUtils;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CheckoutService {

  private final CartRepository cartRepository;
  private final CustomerOrderRepository orderRepository;
  private final PaymentRepository paymentRepository;
  private final ProductRepository productRepository;
  private final DtoMapper dtoMapper;

  public CheckoutService(
      CartRepository cartRepository,
      CustomerOrderRepository orderRepository,
      PaymentRepository paymentRepository,
      ProductRepository productRepository,
      DtoMapper dtoMapper) {
    this.cartRepository = cartRepository;
    this.orderRepository = orderRepository;
    this.paymentRepository = paymentRepository;
    this.productRepository = productRepository;
    this.dtoMapper = dtoMapper;
  }

  @Transactional
  public OrderDto checkout(CheckoutRequest req) {
    User user = SecurityUtils.currentUser();
    Cart cart =
        cartRepository
            .findByUser(user)
            .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Cart is empty"));
    if (cart.getItems().isEmpty()) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "Cart is empty");
    }

    BigDecimal subtotal = BigDecimal.ZERO;
    for (CartItem ci : cart.getItems()) {
      Product p = ci.getProduct();
      if (p.getStatus() != ProductStatus.ACTIVE) {
        throw new ApiException(
            HttpStatus.BAD_REQUEST, "Product no longer available: " + p.getName());
      }
      if (p.getStockQuantity() < ci.getQuantity()) {
        throw new ApiException(
            HttpStatus.BAD_REQUEST, "Insufficient stock for product: " + p.getName());
      }
      BigDecimal line = ci.getUnitPrice().multiply(BigDecimal.valueOf(ci.getQuantity()));
      subtotal = subtotal.add(line);
    }

    BigDecimal total =
        subtotal.add(req.getTaxAmount()).add(req.getShippingAmount());

    CustomerOrder order = new CustomerOrder();
    order.setUser(user);
    order.setOrderNumber(generateOrderNumber());
    order.setStatus(
        req.getPaymentMethod() == PaymentMethod.COD ? OrderStatus.PENDING : OrderStatus.PAID);
    order.setSubtotal(subtotal);
    order.setTaxAmount(req.getTaxAmount());
    order.setShippingAmount(req.getShippingAmount());
    order.setTotalAmount(total);
    order.setShippingName(req.getShippingName());
    order.setShippingLine1(req.getShippingLine1());
    order.setShippingLine2(req.getShippingLine2());
    order.setShippingCity(req.getShippingCity());
    order.setShippingState(req.getShippingState());
    order.setShippingPostalCode(req.getShippingPostalCode());
    order.setShippingCountry(req.getShippingCountry());
    order.setCreatedBy(user);
    order.setUpdatedBy(user);

    for (CartItem ci : cart.getItems()) {
      Product p = productRepository.findById(ci.getProduct().getId()).orElseThrow();
      OrderItem oi = new OrderItem();
      oi.setOrder(order);
      oi.setProduct(p);
      oi.setProductName(p.getName());
      oi.setQuantity(ci.getQuantity());
      oi.setUnitPrice(ci.getUnitPrice());
      oi.setLineTotal(ci.getUnitPrice().multiply(BigDecimal.valueOf(ci.getQuantity())));
      order.getItems().add(oi);

      p.setStockQuantity(p.getStockQuantity() - ci.getQuantity());
      p.setUpdatedAt(Instant.now());
      productRepository.save(p);
    }

    order = orderRepository.save(order);

    Payment pay = new Payment();
    pay.setOrder(order);
    pay.setPaymentMethod(req.getPaymentMethod());
    pay.setAmount(total);
    pay.setCurrency("USD");
    pay.setCardLastFour(sanitizeLastFour(req.getCardLastFour()));
    pay.setCardBrand(req.getCardBrand());
    pay.setTransactionReference("TXN-" + UUID.randomUUID());
    if (req.getPaymentMethod() == PaymentMethod.COD) {
      pay.setStatus(PaymentStatus.PENDING);
      pay.setPaidAt(null);
    } else {
      pay.setStatus(PaymentStatus.COMPLETED);
      pay.setPaidAt(Instant.now());
    }
    paymentRepository.save(pay);

    cart.getItems().clear();
    cart.setUpdatedAt(Instant.now());
    cartRepository.save(cart);

    return dtoMapper.toOrderDto(order, pay);
  }

  private String sanitizeLastFour(String raw) {
    if (raw == null || raw.isBlank()) {
      return null;
    }
    String digits = raw.replaceAll("\\D", "");
    if (digits.length() < 4) {
      return null;
    }
    return digits.substring(digits.length() - 4);
  }

  private String generateOrderNumber() {
    return "ORD-"
        + System.currentTimeMillis()
        + "-"
        + ThreadLocalRandom.current().nextInt(1000, 9999);
  }
}
