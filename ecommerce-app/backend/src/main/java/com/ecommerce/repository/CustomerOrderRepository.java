package com.ecommerce.repository;

import com.ecommerce.entity.CustomerOrder;
import com.ecommerce.entity.User;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerOrderRepository extends JpaRepository<CustomerOrder, Long> {

  @EntityGraph(attributePaths = {"items", "items.product"})
  Optional<CustomerOrder> findByIdAndUser(Long id, User user);

  @EntityGraph(attributePaths = {"items", "items.product", "user"})
  Optional<CustomerOrder> findWithDetailsById(Long id);

  Page<CustomerOrder> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);

  Optional<CustomerOrder> findByOrderNumber(String orderNumber);
}
