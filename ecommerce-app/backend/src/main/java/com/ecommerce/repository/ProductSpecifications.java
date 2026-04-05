package com.ecommerce.repository;

import com.ecommerce.entity.Product;
import com.ecommerce.entity.ProductStatus;
import jakarta.persistence.criteria.JoinType;
import java.math.BigDecimal;
import org.springframework.data.jpa.domain.Specification;

public final class ProductSpecifications {

  private ProductSpecifications() {}

  public static Specification<Product> isActiveForPublic() {
    return (root, query, cb) ->
            cb.equal(root.get("status"), ProductStatus.ACTIVE);
  }

  public static Specification<Product> nameContains(String q) {
    if (q == null || q.isBlank()) {
      return (root, query, cb) -> cb.conjunction();
    }
    String pattern = "%" + q.trim().toLowerCase() + "%";
    return (root, query, cb) -> cb.like(cb.lower(root.get("name")), pattern);
  }

  public static Specification<Product> categoryIdEquals(Long categoryId) {
    if (categoryId == null) {
      return (root, query, cb) -> cb.conjunction();
    }
    return (root, query, cb) ->
            cb.equal(root.join("category", JoinType.INNER).get("id"), categoryId);
  }

  public static Specification<Product> priceBetween(BigDecimal min, BigDecimal max) {
    return (root, query, cb) -> {
      var p = root.<BigDecimal>get("price");

      if (min != null && max != null) {
        return cb.between(p, min, max);
      }
      if (min != null) {
        return cb.greaterThanOrEqualTo(p, min);
      }
      if (max != null) {
        return cb.lessThanOrEqualTo(p, max);
      }
      return cb.conjunction();
    };
  }

  /** Admin: optional status filter */
  public static Specification<Product> statusEquals(ProductStatus status) {
    if (status == null) {
      return (root, query, cb) -> cb.conjunction();
    }
    return (root, query, cb) -> cb.equal(root.get("status"), status);
  }
}