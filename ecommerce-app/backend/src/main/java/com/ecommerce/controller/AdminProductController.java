package com.ecommerce.controller;

import com.ecommerce.dto.AdminProductRequest;
import com.ecommerce.dto.ProductDto;
import com.ecommerce.entity.ProductStatus;
import com.ecommerce.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/products")
public class AdminProductController {

  private final ProductService productService;

  public AdminProductController(ProductService productService) {
    this.productService = productService;
  }

  @GetMapping
  public Page<ProductDto> list(
      @RequestParam(required = false) String q,
      @RequestParam(required = false) Long categoryId,
      @RequestParam(required = false) ProductStatus status,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size) {
    Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
    return productService.adminList(q, categoryId, status, pageable);
  }

  @GetMapping("/{id}")
  public ProductDto get(@PathVariable Long id) {
    return productService.adminGet(id);
  }

  @PostMapping
  public ProductDto create(@Valid @RequestBody AdminProductRequest request) {
    return productService.adminCreate(request);
  }

  @PutMapping("/{id}")
  public ProductDto update(
      @PathVariable Long id, @Valid @RequestBody AdminProductRequest request) {
    return productService.adminUpdate(id, request);
  }

  @DeleteMapping("/{id}")
  public void delete(@PathVariable Long id) {
    productService.adminDelete(id);
  }
}
