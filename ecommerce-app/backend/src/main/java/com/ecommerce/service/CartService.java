package com.ecommerce.service;

import com.ecommerce.dto.AddCartItemRequest;
import com.ecommerce.dto.CartDto;
import com.ecommerce.dto.UpdateCartItemRequest;
import com.ecommerce.entity.Cart;
import com.ecommerce.entity.CartItem;
import com.ecommerce.entity.CartStatus;
import com.ecommerce.entity.Product;
import com.ecommerce.entity.ProductStatus;
import com.ecommerce.entity.User;
import com.ecommerce.exception.ApiException;
import com.ecommerce.repository.CartRepository;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.security.SecurityUtils;
import java.math.BigDecimal;
import java.time.Instant;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CartService {

  private final CartRepository cartRepository;
  private final ProductRepository productRepository;
  private final DtoMapper dtoMapper;

  public CartService(
      CartRepository cartRepository, ProductRepository productRepository, DtoMapper dtoMapper) {
    this.cartRepository = cartRepository;
    this.productRepository = productRepository;
    this.dtoMapper = dtoMapper;
  }

  @Transactional(readOnly = true)
  public CartDto getMyCart() {
    User user = SecurityUtils.currentUser();
    Cart cart = getOrCreateCartEntity(user);
    return dtoMapper.toCartDto(cart);
  }

  @Transactional
  public CartDto addItem(AddCartItemRequest req) {
    User user = SecurityUtils.currentUser();
    Cart cart = getOrCreateCartEntity(user);
    Product product = loadPurchasableProduct(req.getProductId());

    CartItem line =
        cart.getItems().stream()
            .filter(ci -> ci.getProduct().getId().equals(product.getId()))
            .findFirst()
            .orElse(null);

    int newQty = req.getQuantity();
    if (line != null) {
      newQty = line.getQuantity() + req.getQuantity();
    }

    if (product.getStockQuantity() < newQty) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "Insufficient stock for this product");
    }

    if (line == null) {
      line = new CartItem();
      line.setCart(cart);
      line.setProduct(product);
      cart.getItems().add(line);
    }
    line.setQuantity(newQty);
    line.setUnitPrice(product.getPrice());
    line.setUpdatedAt(Instant.now());
    cart.setUpdatedAt(Instant.now());

    cartRepository.save(cart);
    return dtoMapper.toCartDto(cart);
  }

  @Transactional
  public CartDto updateItem(Long cartItemId, UpdateCartItemRequest req) {
    User user = SecurityUtils.currentUser();
    Cart cart =
        cartRepository
            .findByUser(user)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Cart not found"));
    CartItem line =
        cart.getItems().stream()
            .filter(ci -> ci.getId().equals(cartItemId))
            .findFirst()
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Cart line not found"));

    Product product = line.getProduct();
    if (product.getStockQuantity() < req.getQuantity()) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "Insufficient stock for this product");
    }
    line.setQuantity(req.getQuantity());
    line.setUnitPrice(product.getPrice());
    line.setUpdatedAt(Instant.now());
    cart.setUpdatedAt(Instant.now());
    cartRepository.save(cart);
    return dtoMapper.toCartDto(cart);
  }

  @Transactional
  public CartDto removeItem(Long cartItemId) {
    User user = SecurityUtils.currentUser();
    Cart cart =
        cartRepository
            .findByUser(user)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Cart not found"));
    boolean removed =
        cart.getItems().removeIf(
            ci -> {
              if (ci.getId().equals(cartItemId)) {
                return true;
              }
              return false;
            });
    if (!removed) {
      throw new ApiException(HttpStatus.NOT_FOUND, "Cart line not found");
    }
    cart.setUpdatedAt(Instant.now());
    cartRepository.save(cart);
    return dtoMapper.toCartDto(cart);
  }

  private Cart getOrCreateCartEntity(User user) {
    return cartRepository
        .findByUser(user)
        .orElseGet(
            () -> {
              Cart c = new Cart();
              c.setUser(user);
              c.setStatus(CartStatus.ACTIVE);
              return cartRepository.save(c);
            });
  }

  private Product loadPurchasableProduct(Long productId) {
    Product p =
        productRepository
            .findById(productId)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Product not found"));
    if (p.getStatus() != ProductStatus.ACTIVE) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "Product is not available");
    }
    return p;
  }
}
