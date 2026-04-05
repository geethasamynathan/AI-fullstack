package com.ecommerce.repository;

import com.ecommerce.entity.Category;
import com.ecommerce.entity.CategoryStatus;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {

  Optional<Category> findBySlug(String slug);

  boolean existsBySlug(String slug);

  java.util.List<Category> findByStatusOrderByNameAsc(CategoryStatus status);
}
