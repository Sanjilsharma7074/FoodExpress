package com.controller;

import com.service.UserServiceClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import java.util.*;

@Controller
public class PaymentViewController {

  @Autowired
  private UserServiceClient userServiceClient;

  @GetMapping("/")
  public String home(Model model) {
    model.addAttribute("message", "Welcome to Payment Service!");
    return "index";
  }

  // REST API Endpoints
  @GetMapping("/api/payments")
  @ResponseBody
  public List<Map<String, Object>> getAllPayments() {
    List<Map<String, Object>> payments = new ArrayList<>();

    Map<String, Object> payment1 = new HashMap<>();
    payment1.put("id", 1);
    payment1.put("orderId", "ORD-001");
    payment1.put("userId", 1);
    payment1.put("amount", 45.99);
    payment1.put("paymentMethod", "Credit Card");
    payment1.put("cardLast4", "1234");
    payment1.put("status", "Completed");
    payment1.put("transactionId", "TXN-ABC123");
    payment1.put("processedAt", "2024-01-15 12:30:45");
    payments.add(payment1);

    Map<String, Object> payment2 = new HashMap<>();
    payment2.put("id", 2);
    payment2.put("orderId", "ORD-002");
    payment2.put("userId", 2);
    payment2.put("amount", 32.50);
    payment2.put("paymentMethod", "Digital Wallet");
    payment2.put("cardLast4", "N/A");
    payment2.put("status", "Completed");
    payment2.put("transactionId", "TXN-DEF456");
    payment2.put("processedAt", "2024-01-15 11:15:20");
    payments.add(payment2);

    Map<String, Object> payment3 = new HashMap<>();
    payment3.put("id", 3);
    payment3.put("orderId", "ORD-003");
    payment3.put("userId", 3);
    payment3.put("amount", 28.75);
    payment3.put("paymentMethod", "Credit Card");
    payment3.put("cardLast4", "5678");
    payment3.put("status", "Failed");
    payment3.put("transactionId", "TXN-GHI789");
    payment3.put("processedAt", "2024-01-15 10:45:30");
    payments.add(payment3);

    return payments;
  }

  @GetMapping("/api/payment-stats")
  @ResponseBody
  public Map<String, Object> getPaymentStats() {
    Map<String, Object> stats = new HashMap<>();
    stats.put("totalTransactions", 2847);
    stats.put("totalRevenue", 84592.45);
    stats.put("successfulPayments", 2698);
    stats.put("failedPayments", 149);
    stats.put("averageTransactionAmount", 29.73);
    stats.put("creditCardPercentage", 65.2);
    stats.put("digitalWalletPercentage", 34.8);
    return stats;
  }

  // Inter-service communication endpoint
  @GetMapping("/api/payment-user-analysis")
  @ResponseBody
  public Map<String, Object> getPaymentUserAnalysis() {
    Map<String, Object> analysis = new HashMap<>();

    // Get payment stats from this service
    Map<String, Object> paymentStats = getPaymentStats();
    analysis.put("paymentStats", paymentStats);

    // Get user data from user service
    Map<String, Object>[] users = userServiceClient.getUsers();
    analysis.put("registeredUsers", users);

    // Get user stats from user service
    Map<String, Object> userStats = userServiceClient.getUserStats();
    analysis.put("userStats", userStats);

    analysis.put("serviceInteraction", "Payment Service successfully communicated with User Service");
    analysis.put("timestamp", new Date().toString());

    return analysis;
  }
}