package com.orderservice.controller;

import com.orderservice.entity.Order;
import com.orderservice.entity.OrderStatus;
import com.orderservice.service.OrderService;
import com.orderservice.client.UserServiceClient;
import com.orderservice.client.RestaurantServiceClient;
import com.orderservice.client.MenuServiceClient;
import com.orderservice.client.PaymentServiceClient;
import com.orderservice.client.DeliveryServiceClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;
import java.util.Map;

@Controller
@RequestMapping("/orders")
public class OrderViewController {

  @Autowired
  private OrderService orderService;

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

  @GetMapping
  public String viewOrders(Model model) {
    List<Order> orders = orderService.getAllOrders();
    model.addAttribute("orders", orders);
    model.addAttribute("orderStatuses", OrderStatus.values());
    return "orders/list";
  }

  @GetMapping("/{id}")
  public String viewOrderDetails(@PathVariable Long id, Model model) {
    Optional<Order> order = orderService.getOrderById(id);
    if (order.isPresent()) {
      model.addAttribute("order", order.get());
      model.addAttribute("orderStatuses", OrderStatus.values());
      return "orders/details";
    }
    return "redirect:/orders?error=Order not found";
  }

  @GetMapping("/new")
  public String showCreateOrderForm(Model model) {
    model.addAttribute("order", new Order());
    return "orders/create";
  }

  @PostMapping
  public String createOrder(@ModelAttribute Order order, RedirectAttributes redirectAttributes) {
    try {
      Order createdOrder = orderService.createOrder(order);
      redirectAttributes.addFlashAttribute("success", "Order created successfully!");
      return "redirect:/orders/" + createdOrder.getId();
    } catch (Exception e) {
      redirectAttributes.addFlashAttribute("error", "Error creating order: " + e.getMessage());
      return "redirect:/orders/new";
    }
  }

  @PostMapping("/{id}/status")
  public String updateOrderStatus(@PathVariable Long id,
      @RequestParam OrderStatus status,
      RedirectAttributes redirectAttributes) {
    try {
      orderService.updateOrderStatus(id, status);
      redirectAttributes.addFlashAttribute("success", "Order status updated successfully!");
    } catch (RuntimeException e) {
      redirectAttributes.addFlashAttribute("error", "Error updating order status: " + e.getMessage());
    }
    return "redirect:/orders/" + id;
  }

  @PostMapping("/{id}/cancel")
  public String cancelOrder(@PathVariable Long id, RedirectAttributes redirectAttributes) {
    try {
      orderService.cancelOrder(id);
      redirectAttributes.addFlashAttribute("success", "Order cancelled successfully!");
    } catch (RuntimeException e) {
      redirectAttributes.addFlashAttribute("error", "Error cancelling order: " + e.getMessage());
    }
    return "redirect:/orders/" + id;
  }

  @GetMapping("/user/{userId}")
  public String viewUserOrders(@PathVariable Long userId, Model model) {
    List<Order> orders = orderService.getOrdersByUserId(userId);
    model.addAttribute("orders", orders);
    model.addAttribute("userId", userId);
    return "orders/user-orders";
  }

  @GetMapping("/restaurant/{restaurantId}")
  public String viewRestaurantOrders(@PathVariable Long restaurantId, Model model) {
    List<Order> orders = orderService.getOrdersByRestaurantId(restaurantId);
    model.addAttribute("orders", orders);
    model.addAttribute("restaurantId", restaurantId);
    model.addAttribute("orderStatuses", OrderStatus.values());
    return "orders/restaurant-orders";
  }

  // Enhanced endpoints with microservice integration

  @GetMapping("/dashboard")
  public String viewDashboard(Model model) {
    try {
      Map<String, Object> dashboardData = orderService.getOrderDashboardData();
      model.addAttribute("dashboardData", dashboardData);

      // Add service-specific data
      model.addAttribute("users", userServiceClient.getAllUsers());
      model.addAttribute("restaurants", restaurantServiceClient.getAllRestaurants());
      model.addAttribute("menuItems", menuServiceClient.getAllMenuItems());
      model.addAttribute("deliveries", deliveryServiceClient.getAllDeliveries());

      return "orders/dashboard";
    } catch (Exception e) {
      model.addAttribute("error", "Error loading dashboard: " + e.getMessage());
      return "orders/error";
    }
  }

  @GetMapping("/{id}/enhanced")
  public String viewOrderWithServiceData(@PathVariable Long id, Model model) {
    try {
      Map<String, Object> orderData = orderService.getOrderWithServiceData(id);

      if ((Boolean) orderData.getOrDefault("success", false)) {
        model.addAttribute("orderData", orderData);
        model.addAttribute("order", orderData.get("order"));
        model.addAttribute("user", orderData.get("user"));
        model.addAttribute("restaurant", orderData.get("restaurant"));
        model.addAttribute("payment", orderData.get("payment"));
        model.addAttribute("delivery", orderData.get("delivery"));
        return "orders/enhanced-details";
      } else {
        model.addAttribute("error", orderData.get("error"));
        return "orders/error";
      }
    } catch (Exception e) {
      model.addAttribute("error", "Error loading order details: " + e.getMessage());
      return "orders/error";
    }
  }

  @PostMapping("/{id}/process-payment")
  public String processOrderPayment(@PathVariable Long id,
      @RequestParam String paymentMethod,
      @RequestParam String cardNumber,
      RedirectAttributes redirectAttributes) {
    try {
      Optional<Order> orderOptional = orderService.getOrderById(id);
      if (!orderOptional.isPresent()) {
        redirectAttributes.addFlashAttribute("error", "Order not found");
        return "redirect:/orders";
      }

      Order order = orderOptional.get();
      Map<String, Object> paymentDetails = Map.of(
          "paymentMethod", paymentMethod,
          "cardNumber", cardNumber,
          "userEmail", "user@example.com" // This should come from user service
      );

      Map<String, Object> result = orderService.processOrderWithPayment(order, paymentDetails);

      if ("SUCCESS".equals(result.get("paymentStatus"))) {
        redirectAttributes.addFlashAttribute("success", "Payment processed successfully!");
      } else {
        redirectAttributes.addFlashAttribute("error", "Payment failed: " + result.get("error"));
      }

      return "redirect:/orders/" + id + "/enhanced";
    } catch (Exception e) {
      redirectAttributes.addFlashAttribute("error", "Error processing payment: " + e.getMessage());
      return "redirect:/orders/" + id;
    }
  }

  @PostMapping("/{id}/assign-delivery")
  public String assignOrderDelivery(@PathVariable Long id, RedirectAttributes redirectAttributes) {
    try {
      Map<String, Object> result = orderService.assignDeliveryToOrder(id);

      if ((Boolean) result.getOrDefault("deliveryAssigned", false)) {
        redirectAttributes.addFlashAttribute("success", "Delivery assigned successfully!");
      } else {
        redirectAttributes.addFlashAttribute("error", "Failed to assign delivery: " + result.get("error"));
      }

      return "redirect:/orders/" + id + "/enhanced";
    } catch (Exception e) {
      redirectAttributes.addFlashAttribute("error", "Error assigning delivery: " + e.getMessage());
      return "redirect:/orders/" + id;
    }
  }

  // API endpoints for AJAX calls
  @GetMapping("/api/order-service-summary")
  @ResponseBody
  public Map<String, Object> getOrderServiceSummary() {
    return orderService.getOrderDashboardData();
  }

  @GetMapping("/api/restaurants")
  @ResponseBody
  public Map<String, Object>[] getRestaurants() {
    return restaurantServiceClient.getAllRestaurants();
  }

  @GetMapping("/api/menu-items/{restaurantId}")
  @ResponseBody
  public Map<String, Object>[] getMenuItemsByRestaurant(@PathVariable Long restaurantId) {
    return menuServiceClient.getMenuByRestaurant(restaurantId);
  }

  @GetMapping("/api/available-drivers")
  @ResponseBody
  public Map<String, Object>[] getAvailableDrivers() {
    return deliveryServiceClient.getAvailableDrivers();
  }
}