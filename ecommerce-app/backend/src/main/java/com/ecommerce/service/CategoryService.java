package com.ecommerce.service;

import com.ecommerce.dto.AdminCategoryRequest;
import com.ecommerce.dto.CategoryDto;
import com.ecommerce.entity.Category;
import com.ecommerce.entity.CategoryStatus;
import com.ecommerce.entity.User;
import com.ecommerce.exception.ApiException;
import com.ecommerce.repository.CategoryRepository;
import com.ecommerce.security.SecurityUtils;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoryService {

  private final CategoryRepository categoryRepository;
  private final DtoMapper dtoMapper;

  public CategoryService(CategoryRepository categoryRepository, DtoMapper dtoMapper) {
    this.categoryRepository = categoryRepository;
    this.dtoMapper = dtoMapper;
  }

  @Transactional(readOnly = true)
  public List<CategoryDto> listActive() {
    return categoryRepository.findByStatusOrderByNameAsc(CategoryStatus.ACTIVE).stream()
        .map(dtoMapper::toCategoryDto)
        .toList();
  }

  @Transactional(readOnly = true)
  public List<CategoryDto> adminListAll() {
    return categoryRepository.findAll().stream().map(dtoMapper::toCategoryDto).toList();
  }

  @Transactional(readOnly = true)
  public CategoryDto adminGet(Long id) {
    Category c =
        categoryRepository
            .findById(id)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Category not found"));
    return dtoMapper.toCategoryDto(c);
  }

  @Transactional
  public CategoryDto adminCreate(AdminCategoryRequest req) {
    User admin = SecurityUtils.currentUser();
    if (categoryRepository.findBySlug(req.getSlug()).isPresent()) {
      throw new ApiException(HttpStatus.CONFLICT, "Slug already exists");
    }
    Category c = new Category();
    apply(admin, c, req, true);
    c = categoryRepository.save(c);
    return dtoMapper.toCategoryDto(c);
  }

  @Transactional
  public CategoryDto adminUpdate(Long id, AdminCategoryRequest req) {
    User admin = SecurityUtils.currentUser();
    Category c =
        categoryRepository
            .findById(id)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Category not found"));
    categoryRepository
        .findBySlug(req.getSlug())
        .ifPresent(
            other -> {
              if (!other.getId().equals(id)) {
                throw new ApiException(HttpStatus.CONFLICT, "Slug already exists");
              }
            });
    apply(admin, c, req, false);
    c = categoryRepository.save(c);
    return dtoMapper.toCategoryDto(c);
  }

  @Transactional
  public void adminDelete(Long id) {
    if (!categoryRepository.existsById(id)) {
      throw new ApiException(HttpStatus.NOT_FOUND, "Category not found");
    }
    categoryRepository.deleteById(id);
  }

  private void apply(User admin, Category c, AdminCategoryRequest req, boolean create) {
    c.setName(req.getName());
    c.setSlug(req.getSlug());
    c.setDescription(req.getDescription());
    c.setStatus(req.getStatus());
    c.setUpdatedBy(admin);
    if (create) {
      c.setCreatedBy(admin);
    }
  }
}
