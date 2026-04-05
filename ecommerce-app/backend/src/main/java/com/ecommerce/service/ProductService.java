package com.ecommerce.service;

import com.ecommerce.dto.AdminProductRequest;
import com.ecommerce.dto.ProductDto;
import com.ecommerce.entity.Category;
import com.ecommerce.entity.Product;
import com.ecommerce.entity.ProductStatus;
import com.ecommerce.entity.User;
import com.ecommerce.exception.ApiException;
import com.ecommerce.repository.CategoryRepository;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.ProductSpecifications;
import com.ecommerce.security.SecurityUtils;
import java.math.BigDecimal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {

  private final ProductRepository productRepository;
  private final CategoryRepository categoryRepository;
  private final DtoMapper dtoMapper;

  public ProductService(
      ProductRepository productRepository,
      CategoryRepository categoryRepository,
      DtoMapper dtoMapper) {
    this.productRepository = productRepository;
    this.categoryRepository = categoryRepository;
    this.dtoMapper = dtoMapper;
  }

  @Transactional(readOnly = true)
  public Page<ProductDto> searchPublic(
      String q, Long categoryId, BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable) {
    Specification<Product> spec =
        Specification.allOf(
            ProductSpecifications.isActiveForPublic(),
            ProductSpecifications.nameContains(q),
            ProductSpecifications.categoryIdEquals(categoryId),
            ProductSpecifications.priceBetween(minPrice, maxPrice));
    return productRepository.findAll(spec, pageable).map(dtoMapper::toProductDto);
  }

  @Transactional(readOnly = true)
  public ProductDto getByIdPublic(Long id) {
    Product p =
        productRepository
            .findById(id)
            .filter(x -> x.getStatus() == ProductStatus.ACTIVE)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Product not found"));
    return dtoMapper.toProductDto(p);
  }

  @Transactional(readOnly = true)
  public Page<ProductDto> adminList(
      String q, Long categoryId, ProductStatus status, Pageable pageable) {
    Specification<Product> spec =
        Specification.allOf(
            ProductSpecifications.nameContains(q),
            ProductSpecifications.categoryIdEquals(categoryId),
            ProductSpecifications.statusEquals(status));
    return productRepository.findAll(spec, pageable).map(dtoMapper::toProductDto);
  }

  @Transactional(readOnly = true)
  public ProductDto adminGet(Long id) {
    Product p =
        productRepository
            .findById(id)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Product not found"));
    return dtoMapper.toProductDto(p);
  }

  @Transactional
  public ProductDto adminCreate(AdminProductRequest req) {
    User admin = SecurityUtils.currentUser();
    Category cat =
        categoryRepository
            .findById(req.getCategoryId())
            .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Invalid category"));
    if (productRepository.findBySlug(req.getSlug()).isPresent()) {
      throw new ApiException(HttpStatus.CONFLICT, "Slug already exists");
    }
    Product p = new Product();
    apply(admin, p, cat, req);
    p = productRepository.save(p);
    return dtoMapper.toProductDto(p);
  }

  @Transactional
  public ProductDto adminUpdate(Long id, AdminProductRequest req) {
    User admin = SecurityUtils.currentUser();
    Product p =
        productRepository
            .findById(id)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Product not found"));
    Category cat =
        categoryRepository
            .findById(req.getCategoryId())
            .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Invalid category"));
    productRepository
        .findBySlug(req.getSlug())
        .ifPresent(
            other -> {
              if (!other.getId().equals(id)) {
                throw new ApiException(HttpStatus.CONFLICT, "Slug already exists");
              }
            });
    apply(admin, p, cat, req);
    p = productRepository.save(p);
    return dtoMapper.toProductDto(p);
  }

  @Transactional
  public void adminDelete(Long id) {
    if (!productRepository.existsById(id)) {
      throw new ApiException(HttpStatus.NOT_FOUND, "Product not found");
    }
    productRepository.deleteById(id);
  }

  private void apply(User admin, Product p, Category cat, AdminProductRequest req) {
    p.setCategory(cat);
    p.setName(req.getName());
    p.setSlug(req.getSlug());
    p.setDescription(req.getDescription());
    p.setPrice(req.getPrice());
    p.setStockQuantity(req.getStockQuantity());
    p.setSku(req.getSku());
    p.setImageUrl(req.getImageUrl());
    p.setStatus(req.getStatus());
    p.setUpdatedBy(admin);
    if (p.getId() == null) {
      p.setCreatedBy(admin);
    }
  }
}
