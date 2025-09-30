package com.orderservice.controller;

import com.orderservice.entity.Order;
import com.orderservice.entity.OrderStatus;
import com.orderservice.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {

  @Autowired
  private OrderService orderService;

  @GetMapping
  public ResponseEntity<List<Order>> getAllOrders() {
    List<Order> orders = orderService.getAllOrders();
    return ResponseEntity.ok(orders);
  }

  @GetMapping("/{id}")
  public ResponseEntity<Order> getOrderById(@PathVariable Long id) {
    Optional<Order> order = orderService.getOrderById(id);
    return order.map(ResponseEntity::ok)
        .orElse(ResponseEntity.notFound().build());
  }

  @GetMapping("/user/{userId}")
  public ResponseEntity<List<Order>> getOrdersByUserId(@PathVariable Long userId) {
    List<Order> orders = orderService.getOrdersByUserId(userId);
    return ResponseEntity.ok(orders);
  }

  @GetMapping("/restaurant/{restaurantId}")
  public ResponseEntity<List<Order>> getOrdersByRestaurantId(@PathVariable Long restaurantId) {
    List<Order> orders = orderService.getOrdersByRestaurantId(restaurantId);
    return ResponseEntity.ok(orders);
  }

  @GetMapping("/status/{status}")
  public ResponseEntity<List<Order>> getOrdersByStatus(@PathVariable OrderStatus status) {
    List<Order> orders = orderService.getOrdersByStatus(status);
    return ResponseEntity.ok(orders);
  }

  @PostMapping
  public ResponseEntity<Order> createOrder(@Valid @RequestBody Order order) {
    try {
      Order createdOrder = orderService.createOrder(order);
      return ResponseEntity.status(HttpStatus.CREATED).body(createdOrder);
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
    }
  }

  @PutMapping("/{id}/status")
  public ResponseEntity<Order> updateOrderStatus(@PathVariable Long id, @RequestBody OrderStatus status) {
    try {
      Order updatedOrder = orderService.updateOrderStatus(id, status);
      return ResponseEntity.ok(updatedOrder);
    } catch (RuntimeException e) {
      return ResponseEntity.notFound().build();
    }
  }

  @PutMapping("/{id}")
  public ResponseEntity<Order> updateOrder(@PathVariable Long id, @Valid @RequestBody Order orderDetails) {
    try {
      Order updatedOrder = orderService.updateOrder(id, orderDetails);
      return ResponseEntity.ok(updatedOrder);
    } catch (RuntimeException e) {
      return ResponseEntity.notFound().build();
    }
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteOrder(@PathVariable Long id) {
    try {
      orderService.deleteOrder(id);
      return ResponseEntity.noContent().build();
    } catch (RuntimeException e) {
      return ResponseEntity.notFound().build();
    }
  }

  @PutMapping("/{id}/cancel")
  public ResponseEntity<Order> cancelOrder(@PathVariable Long id) {
    try {
      Order cancelledOrder = orderService.cancelOrder(id);
      return ResponseEntity.ok(cancelledOrder);
    } catch (RuntimeException e) {
      return ResponseEntity.badRequest().build();
    }
  }

  @GetMapping("/restaurant/{restaurantId}/active-count")
  public ResponseEntity<Long> getActiveOrdersCount(@PathVariable Long restaurantId) {
    Long count = orderService.getActiveOrdersCountByRestaurant(restaurantId);
    return ResponseEntity.ok(count);
  }

  @GetMapping("/date-range")
  public ResponseEntity<List<Order>> getOrdersByDateRange(
      @RequestParam LocalDateTime startDate,
      @RequestParam LocalDateTime endDate) {
    List<Order> orders = orderService.getOrdersByDateRange(startDate, endDate);
    return ResponseEntity.ok(orders);
  }

  // Enhanced endpoints with microservice integration

  @PostMapping("/with-validation")
  public ResponseEntity<Order> createOrderWithValidation(@Valid @RequestBody Order order) {
    try {
      Order createdOrder = orderService.createOrderWithValidation(order);
      return ResponseEntity.status(HttpStatus.CREATED).body(createdOrder);
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
    }
  }

  @PostMapping("/process-with-payment")
  public ResponseEntity<Map<String, Object>> processOrderWithPayment(
      @Valid @RequestBody Map<String, Object> orderRequest) {
    try {
      Order order = (Order) orderRequest.get("order");
      Map<String, Object> paymentDetails = (Map<String, Object>) orderRequest.get("paymentDetails");

      Map<String, Object> result = orderService.processOrderWithPayment(order, paymentDetails);
      return ResponseEntity.ok(result);
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
    }
  }

  @PostMapping("/{id}/assign-delivery")
  public ResponseEntity<Map<String, Object>> assignDelivery(@PathVariable Long id) {
    try {
      Map<String, Object> result = orderService.assignDeliveryToOrder(id);
      if ((Boolean) result.getOrDefault("deliveryAssigned", false)) {
        return ResponseEntity.ok(result);
      } else {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(result);
      }
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
    }
  }

  @GetMapping("/{id}/with-service-data")
  public ResponseEntity<Map<String, Object>> getOrderWithServiceData(@PathVariable Long id) {
    try {
      Map<String, Object> result = orderService.getOrderWithServiceData(id);
      if ((Boolean) result.getOrDefault("success", false)) {
        return ResponseEntity.ok(result);
      } else {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(result);
      }
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
    }
  }

  @GetMapping("/dashboard")
  public ResponseEntity<Map<String, Object>> getOrderDashboard() {
    try {
      Map<String, Object> dashboard = orderService.getOrderDashboardData();
      return ResponseEntity.ok(dashboard);
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
    }
  }

  @PostMapping("/{id}/complete-workflow")
  public ResponseEntity<Map<String, Object>> completeOrderWorkflow(
      @PathVariable Long id,
      @RequestBody Map<String, Object> paymentDetails) {
    try {
      // Get order
      Optional<Order> orderOptional = orderService.getOrderById(id);
      if (!orderOptional.isPresent()) {
        return ResponseEntity.notFound().build();
      }

      Order order = orderOptional.get();
      Map<String, Object> workflowResult = Map.of();

      // Process payment if order is pending
      if (order.getStatus() == OrderStatus.PENDING) {
        workflowResult = orderService.processOrderWithPayment(order, paymentDetails);

        // If payment successful, update status to preparing
        if ("SUCCESS".equals(workflowResult.get("paymentStatus"))) {
          orderService.updateOrderStatus(id, OrderStatus.PREPARING);
        }
      }

      // Assign delivery if order is preparing
      if (order.getStatus() == OrderStatus.PREPARING) {
        Map<String, Object> deliveryResult = orderService.assignDeliveryToOrder(id);
        workflowResult.putAll(deliveryResult);
      }

      return ResponseEntity.ok(workflowResult);

    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
    }
  }
}