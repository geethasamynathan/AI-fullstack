package com.ecommerce.controller;

import com.ecommerce.dto.AddCartItemRequest;
import com.ecommerce.dto.CartDto;
import com.ecommerce.dto.UpdateCartItemRequest;
import com.ecommerce.service.CartService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cart")
public class CartController {

  private final CartService cartService;

  public CartController(CartService cartService) {
    this.cartService = cartService;
  }

  @GetMapping
  public CartDto get() {
    return cartService.getMyCart();
  }

  @PostMapping("/items")
  public CartDto add(@Valid @RequestBody AddCartItemRequest request) {
    return cartService.addItem(request);
  }

  @PutMapping("/items/{cartItemId}")
  public CartDto update(
      @PathVariable Long cartItemId, @Valid @RequestBody UpdateCartItemRequest request) {
    return cartService.updateItem(cartItemId, request);
  }

  @DeleteMapping("/items/{cartItemId}")
  public CartDto remove(@PathVariable Long cartItemId) {
    return cartService.removeItem(cartItemId);
  }
}
