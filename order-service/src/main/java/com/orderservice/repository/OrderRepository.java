package com.orderservice.repository;

import com.orderservice.entity.Order;
import com.orderservice.entity.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

  List<Order> findByUserId(Long userId);

  List<Order> findByRestaurantId(Long restaurantId);

  List<Order> findByStatus(OrderStatus status);

  List<Order> findByUserIdAndStatus(Long userId, OrderStatus status);

  List<Order> findByRestaurantIdAndStatus(Long restaurantId, OrderStatus status);

  @Query("SELECT o FROM Order o WHERE o.createdAt BETWEEN :startDate AND :endDate")
  List<Order> findOrdersByDateRange(@Param("startDate") LocalDateTime startDate,
      @Param("endDate") LocalDateTime endDate);

  @Query("SELECT o FROM Order o WHERE o.userId = :userId ORDER BY o.createdAt DESC")
  List<Order> findByUserIdOrderByCreatedAtDesc(@Param("userId") Long userId);

  @Query("SELECT COUNT(o) FROM Order o WHERE o.restaurantId = :restaurantId AND o.status = :status")
  Long countByRestaurantIdAndStatus(@Param("restaurantId") Long restaurantId,
      @Param("status") OrderStatus status);

  @Query("SELECT COUNT(o) FROM Order o WHERE o.status = :status")
  Long countByStatus(@Param("status") OrderStatus status);
}