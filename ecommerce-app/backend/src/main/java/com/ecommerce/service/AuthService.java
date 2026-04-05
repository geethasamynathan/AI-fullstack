package com.ecommerce.service;

import com.ecommerce.dto.AuthLoginRequest;
import com.ecommerce.dto.AuthRegisterRequest;
import com.ecommerce.dto.AuthResponse;
import com.ecommerce.entity.Cart;
import com.ecommerce.entity.CartStatus;
import com.ecommerce.entity.User;
import com.ecommerce.entity.UserRole;
import com.ecommerce.entity.UserStatus;
import com.ecommerce.exception.ApiException;
import com.ecommerce.repository.CartRepository;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.security.JwtTokenProvider;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

  private final UserRepository userRepository;
  private final CartRepository cartRepository;
  private final PasswordEncoder passwordEncoder;
  private final AuthenticationManager authenticationManager;
  private final JwtTokenProvider jwtTokenProvider;

  public AuthService(
      UserRepository userRepository,
      CartRepository cartRepository,
      PasswordEncoder passwordEncoder,
      AuthenticationManager authenticationManager,
      JwtTokenProvider jwtTokenProvider) {
    this.userRepository = userRepository;
    this.cartRepository = cartRepository;
    this.passwordEncoder = passwordEncoder;
    this.authenticationManager = authenticationManager;
    this.jwtTokenProvider = jwtTokenProvider;
  }

  @Transactional
  public AuthResponse register(AuthRegisterRequest req) {
    if (userRepository.existsByEmail(req.getEmail())) {
      throw new ApiException(HttpStatus.CONFLICT, "Email already registered");
    }
    User user = new User();
    user.setEmail(req.getEmail().trim().toLowerCase());
    user.setPasswordHash(passwordEncoder.encode(req.getPassword()));
    user.setFirstName(req.getFirstName().trim());
    user.setLastName(req.getLastName().trim());
    user.setPhone(req.getPhone());
    user.setRole(UserRole.CUSTOMER);
    user.setStatus(UserStatus.ACTIVE);
    user = userRepository.save(user);

    Cart cart = new Cart();
    cart.setUser(user);
    cart.setStatus(CartStatus.ACTIVE);
    cartRepository.save(cart);

    return buildAuthResponse(user);
  }

  @Transactional(readOnly = true)
  public AuthResponse login(AuthLoginRequest req) {
    Authentication auth =
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                req.getEmail().trim().toLowerCase(), req.getPassword()));
    User user = (User) auth.getPrincipal();
    return buildAuthResponse(user);
  }

  private AuthResponse buildAuthResponse(User user) {
    String token = jwtTokenProvider.generateToken(user);
    return AuthResponse.builder()
        .accessToken(token)
        .tokenType("Bearer")
        .userId(user.getId())
        .email(user.getEmail())
        .role(user.getRole())
        .firstName(user.getFirstName())
        .lastName(user.getLastName())
        .build();
  }
}
