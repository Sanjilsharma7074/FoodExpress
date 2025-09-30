package com.orderservice.service;

import com.orderservice.entity.Order;
import com.orderservice.entity.OrderItem;
import com.orderservice.entity.OrderStatus;
import com.orderservice.repository.OrderRepository;
import com.orderservice.client.UserServiceClient;
import com.orderservice.client.RestaurantServiceClient;
import com.orderservice.client.MenuServiceClient;
import com.orderservice.client.PaymentServiceClient;
import com.orderservice.client.DeliveryServiceClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.util.HashMap;

@Service
@Transactional
public class OrderService {

  @Autowired
  private OrderRepository orderRepository;

  @Autowired
  private UserServiceClient userServiceClient;

  @Autowired
  private RestaurantServiceClient restaurantServiceClient;

  @Autowired
  private MenuServiceClient menuServiceClient;

  @Autowired
  private PaymentServiceClient paymentServiceClient;

  @Autowired
  private DeliveryServiceClient deliveryServiceClient;

  public List<Order> getAllOrders() {
    return orderRepository.findAll();
  }

  public Optional<Order> getOrderById(Long id) {
    return orderRepository.findById(id);
  }

  public List<Order> getOrdersByUserId(Long userId) {
    return orderRepository.findByUserIdOrderByCreatedAtDesc(userId);
  }

  public List<Order> getOrdersByRestaurantId(Long restaurantId) {
    return orderRepository.findByRestaurantId(restaurantId);
  }

  public List<Order> getOrdersByStatus(OrderStatus status) {
    return orderRepository.findByStatus(status);
  }

  public Order createOrder(Order order) {
    order.setStatus(OrderStatus.PENDING);

    // Calculate total amount from order items
    BigDecimal totalAmount = BigDecimal.ZERO;
    if (order.getOrderItems() != null) {
      for (OrderItem item : order.getOrderItems()) {
        item.setOrder(order);
        totalAmount = totalAmount.add(item.getSubtotal());
      }
    }
    order.setTotalAmount(totalAmount);

    return orderRepository.save(order);
  }

  public Order updateOrderStatus(Long orderId, OrderStatus status) {
    Optional<Order> orderOptional = orderRepository.findById(orderId);
    if (orderOptional.isPresent()) {
      Order order = orderOptional.get();
      order.setStatus(status);
      return orderRepository.save(order);
    }
    throw new RuntimeException("Order not found with id: " + orderId);
  }

  public Order updateOrder(Long orderId, Order orderDetails) {
    Optional<Order> orderOptional = orderRepository.findById(orderId);
    if (orderOptional.isPresent()) {
      Order order = orderOptional.get();
      order.setDeliveryAddress(orderDetails.getDeliveryAddress());
      order.setNotes(orderDetails.getNotes());
      if (orderDetails.getStatus() != null) {
        order.setStatus(orderDetails.getStatus());
      }
      return orderRepository.save(order);
    }
    throw new RuntimeException("Order not found with id: " + orderId);
  }

  public void deleteOrder(Long orderId) {
    if (orderRepository.existsById(orderId)) {
      orderRepository.deleteById(orderId);
    } else {
      throw new RuntimeException("Order not found with id: " + orderId);
    }
  }

  public List<Order> getOrdersByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
    return orderRepository.findOrdersByDateRange(startDate, endDate);
  }

  public Long getActiveOrdersCountByRestaurant(Long restaurantId) {
    return orderRepository.countByRestaurantIdAndStatus(restaurantId, OrderStatus.PREPARING) +
        orderRepository.countByRestaurantIdAndStatus(restaurantId, OrderStatus.CONFIRMED) +
        orderRepository.countByRestaurantIdAndStatus(restaurantId, OrderStatus.OUT_FOR_DELIVERY);
  }

  public boolean canCancelOrder(Long orderId) {
    Optional<Order> orderOptional = orderRepository.findById(orderId);
    if (orderOptional.isPresent()) {
      Order order = orderOptional.get();
      return order.getStatus() == OrderStatus.PENDING ||
          order.getStatus() == OrderStatus.CONFIRMED;
    }
    return false;
  }

  public Order cancelOrder(Long orderId) {
    if (canCancelOrder(orderId)) {
      return updateOrderStatus(orderId, OrderStatus.CANCELLED);
    }
    throw new RuntimeException("Cannot cancel order with id: " + orderId + ". Order may be already in progress.");
  }

  // Enhanced methods with microservice integration

  public Order createOrderWithValidation(Order order) {
    // Validate user exists
    if (!userServiceClient.validateUser(order.getUserId())) {
      throw new RuntimeException("Invalid user ID: " + order.getUserId());
    }

    // Validate restaurant exists
    if (!restaurantServiceClient.validateRestaurant(order.getRestaurantId())) {
      throw new RuntimeException("Invalid restaurant ID: " + order.getRestaurantId());
    }

    // Validate menu items and calculate total
    BigDecimal totalAmount = BigDecimal.ZERO;
    if (order.getOrderItems() != null) {
      for (OrderItem item : order.getOrderItems()) {
        if (!menuServiceClient.validateMenuItem(item.getMenuItemId())) {
          throw new RuntimeException("Invalid or unavailable menu item ID: " + item.getMenuItemId());
        }
        item.setOrder(order);
        totalAmount = totalAmount.add(item.getSubtotal());
      }
    }

    order.setTotalAmount(totalAmount);
    order.setStatus(OrderStatus.PENDING);

    return orderRepository.save(order);
  }

  public Map<String, Object> processOrderWithPayment(Order order, Map<String, Object> paymentDetails) {
    Map<String, Object> result = new HashMap<>();

    try {
      // Create order with validation
      Order createdOrder = createOrderWithValidation(order);
      result.put("order", createdOrder);
      result.put("orderCreated", true);

      // Process payment
      Map<String, Object> paymentRequest = new HashMap<>();
      paymentRequest.put("orderId", "ORD-" + createdOrder.getId());
      paymentRequest.put("amount", createdOrder.getTotalAmount());
      paymentRequest.putAll(paymentDetails);

      Map<String, Object> paymentResult = paymentServiceClient.processPayment(paymentRequest);
      result.put("paymentResult", paymentResult);

      // Update order status based on payment result
      if ("COMPLETED".equals(paymentResult.get("status"))) {
        updateOrderStatus(createdOrder.getId(), OrderStatus.CONFIRMED);
        result.put("orderStatus", "CONFIRMED");
        result.put("paymentStatus", "SUCCESS");
      } else {
        updateOrderStatus(createdOrder.getId(), OrderStatus.CANCELLED);
        result.put("orderStatus", "CANCELLED_DUE_TO_PAYMENT_FAILURE");
        result.put("paymentStatus", "FAILED");
      }

      return result;

    } catch (Exception e) {
      result.put("error", e.getMessage());
      result.put("orderCreated", false);
      result.put("paymentStatus", "NOT_ATTEMPTED");
      return result;
    }
  }

  public Map<String, Object> assignDeliveryToOrder(Long orderId) {
    Map<String, Object> result = new HashMap<>();

    try {
      Optional<Order> orderOptional = orderRepository.findById(orderId);
      if (!orderOptional.isPresent()) {
        throw new RuntimeException("Order not found with id: " + orderId);
      }

      Order order = orderOptional.get();

      if (order.getStatus() != OrderStatus.PREPARING) {
        throw new RuntimeException("Order must be in PREPARING status to assign delivery");
      }

      // Create delivery request
      Map<String, Object> deliveryRequest = new HashMap<>();
      deliveryRequest.put("orderId", "ORD-" + orderId);
      deliveryRequest.put("restaurantId", order.getRestaurantId());
      deliveryRequest.put("deliveryAddress", order.getDeliveryAddress());
      deliveryRequest.put("customerNotes", order.getNotes());

      // Assign delivery
      Map<String, Object> deliveryResult = deliveryServiceClient.assignDelivery(deliveryRequest);
      result.put("deliveryResult", deliveryResult);

      // Update order status
      if (!"FAILED".equals(deliveryResult.get("status"))) {
        updateOrderStatus(orderId, OrderStatus.OUT_FOR_DELIVERY);
        result.put("orderStatus", "OUT_FOR_DELIVERY");
        result.put("deliveryAssigned", true);
      } else {
        result.put("orderStatus", order.getStatus().toString());
        result.put("deliveryAssigned", false);
      }

      return result;

    } catch (Exception e) {
      result.put("error", e.getMessage());
      result.put("deliveryAssigned", false);
      return result;
    }
  }

  public Map<String, Object> getOrderWithServiceData(Long orderId) {
    Map<String, Object> result = new HashMap<>();

    try {
      Optional<Order> orderOptional = orderRepository.findById(orderId);
      if (!orderOptional.isPresent()) {
        throw new RuntimeException("Order not found with id: " + orderId);
      }

      Order order = orderOptional.get();
      result.put("order", order);

      // Get user data
      Map<String, Object> userData = userServiceClient.getUserById(order.getUserId());
      result.put("user", userData);

      // Get restaurant data
      Map<String, Object> restaurantData = restaurantServiceClient.getRestaurantById(order.getRestaurantId());
      result.put("restaurant", restaurantData);

      // Get menu items data for order items
      if (order.getOrderItems() != null) {
        for (OrderItem item : order.getOrderItems()) {
          Map<String, Object> menuItemData = menuServiceClient.getMenuItemById(item.getMenuItemId());
          if (menuItemData != null) {
            item.setItemName(menuItemData.get("name").toString());
          }
        }
      }

      // Get payment data
      Map<String, Object> paymentData = paymentServiceClient.getPaymentByOrderId("ORD-" + orderId);
      result.put("payment", paymentData);

      // Get delivery data
      Map<String, Object> deliveryData = deliveryServiceClient.getDeliveryByOrderId("ORD-" + orderId);
      result.put("delivery", deliveryData);

      result.put("success", true);
      return result;

    } catch (Exception e) {
      result.put("error", e.getMessage());
      result.put("success", false);
      return result;
    }
  }

  public Map<String, Object> getOrderDashboardData() {
    Map<String, Object> dashboard = new HashMap<>();

    try {
      // Order statistics
      Map<String, Object> orderStats = new HashMap<>();
      orderStats.put("totalOrders", orderRepository.count());
      orderStats.put("pendingOrders", orderRepository.countByStatus(OrderStatus.PENDING));
      orderStats.put("confirmedOrders", orderRepository.countByStatus(OrderStatus.CONFIRMED));
      orderStats.put("preparingOrders", orderRepository.countByStatus(OrderStatus.PREPARING));
      orderStats.put("outForDeliveryOrders", orderRepository.countByStatus(OrderStatus.OUT_FOR_DELIVERY));
      orderStats.put("deliveredOrders", orderRepository.countByStatus(OrderStatus.DELIVERED));
      orderStats.put("cancelledOrders", orderRepository.countByStatus(OrderStatus.CANCELLED));
      dashboard.put("orderStats", orderStats);

      // Service data
      dashboard.put("userStats", userServiceClient.getUserStats());
      dashboard.put("restaurantStats", restaurantServiceClient.getRestaurantStats());
      dashboard.put("menuStats", menuServiceClient.getMenuStats());
      dashboard.put("paymentStats", paymentServiceClient.getPaymentStats());
      dashboard.put("deliveryStats", deliveryServiceClient.getDeliveryStats());

      dashboard.put("serviceInteraction", "Order Service successfully communicated with all microservices");
      dashboard.put("timestamp", LocalDateTime.now().toString());
      dashboard.put("success", true);

      return dashboard;

    } catch (Exception e) {
      dashboard.put("error", e.getMessage());
      dashboard.put("success", false);
      return dashboard;
    }
  }
}