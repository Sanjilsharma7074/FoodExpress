package com.controller;

import com.service.AuthServiceClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import java.util.*;

@Controller
public class UserViewController {

  @Autowired
  private AuthServiceClient authServiceClient;

  @GetMapping("/")
  public String home(Model model) {
    model.addAttribute("message", "Welcome to User Service!");
    return "index";
  }

  // REST API Endpoints
  @GetMapping("/api/users")
  @ResponseBody
  public List<Map<String, Object>> getAllUsers() {
    List<Map<String, Object>> users = new ArrayList<>();

    Map<String, Object> user1 = new HashMap<>();
    user1.put("id", 1);
    user1.put("name", "John Doe");
    user1.put("email", "john.doe@example.com");
    user1.put("phone", "+1234567890");
    user1.put("address", "123 Main St, City, State");
    user1.put("status", "Active");
    users.add(user1);

    Map<String, Object> user2 = new HashMap<>();
    user2.put("id", 2);
    user2.put("name", "Jane Smith");
    user2.put("email", "jane.smith@example.com");
    user2.put("phone", "+1987654321");
    user2.put("address", "456 Oak Ave, City, State");
    user2.put("status", "Active");
    users.add(user2);

    Map<String, Object> user3 = new HashMap<>();
    user3.put("id", 3);
    user3.put("name", "Mike Johnson");
    user3.put("email", "mike.johnson@example.com");
    user3.put("phone", "+1555123456");
    user3.put("address", "789 Pine Rd, City, State");
    user3.put("status", "Inactive");
    users.add(user3);

    return users;
  }

  @GetMapping("/api/user-stats")
  @ResponseBody
  public Map<String, Object> getUserStats() {
    Map<String, Object> stats = new HashMap<>();
    stats.put("totalUsers", 1247);
    stats.put("activeUsers", 1156);
    stats.put("newUsersThisMonth", 89);
    stats.put("premiumUsers", 234);
    return stats;
  }

  // Inter-service communication endpoint
  @GetMapping("/api/user-auth-summary")
  @ResponseBody
  public Map<String, Object> getUserAuthSummary() {
    Map<String, Object> summary = new HashMap<>();

    // Get user stats from this service
    Map<String, Object> userStats = getUserStats();
    summary.put("userStats", userStats);

    // Get auth stats from auth service
    Map<String, Object> authStats = authServiceClient.getAuthStats();
    summary.put("authStats", authStats);

    // Validate auth service connection
    boolean authServiceConnected = authServiceClient.validateUser("dummy-token");
    summary.put("authServiceConnected", authServiceConnected);

    summary.put("serviceInteraction", "User Service successfully communicated with Auth Service");
    summary.put("timestamp", new Date().toString());

    return summary;
  }
}