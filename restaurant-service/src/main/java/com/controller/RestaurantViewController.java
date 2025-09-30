package com.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import java.util.*;

@Controller
public class RestaurantViewController {

  @GetMapping("/")
  public String home(Model model) {
    model.addAttribute("message", "Welcome to Restaurant Service!");
    return "index";
  }

  // REST API Endpoints
  @GetMapping("/api/restaurants")
  @ResponseBody
  public List<Map<String, Object>> getAllRestaurants() {
    List<Map<String, Object>> restaurants = new ArrayList<>();

    Map<String, Object> restaurant1 = new HashMap<>();
    restaurant1.put("id", 1);
    restaurant1.put("name", "Mario's Italian Kitchen");
    restaurant1.put("cuisine", "Italian");
    restaurant1.put("address", "123 Main Street, Downtown");
    restaurant1.put("phone", "+1-555-0123");
    restaurant1.put("rating", 4.5);
    restaurant1.put("deliveryTime", "30-45 min");
    restaurant1.put("status", "Open");
    restaurant1.put("minOrder", 15.00);
    restaurants.add(restaurant1);

    Map<String, Object> restaurant2 = new HashMap<>();
    restaurant2.put("id", 2);
    restaurant2.put("name", "Dragon Palace");
    restaurant2.put("cuisine", "Chinese");
    restaurant2.put("address", "456 Oak Avenue, Chinatown");
    restaurant2.put("phone", "+1-555-0456");
    restaurant2.put("rating", 4.2);
    restaurant2.put("deliveryTime", "25-40 min");
    restaurant2.put("status", "Open");
    restaurant2.put("minOrder", 20.00);
    restaurants.add(restaurant2);

    Map<String, Object> restaurant3 = new HashMap<>();
    restaurant3.put("id", 3);
    restaurant3.put("name", "Burger Haven");
    restaurant3.put("cuisine", "American");
    restaurant3.put("address", "789 Pine Road, Midtown");
    restaurant3.put("phone", "+1-555-0789");
    restaurant3.put("rating", 4.0);
    restaurant3.put("deliveryTime", "20-35 min");
    restaurant3.put("status", "Closed");
    restaurant3.put("minOrder", 12.00);
    restaurants.add(restaurant3);

    return restaurants;
  }

  @GetMapping("/api/restaurant-stats")
  @ResponseBody
  public Map<String, Object> getRestaurantStats() {
    Map<String, Object> stats = new HashMap<>();
    stats.put("totalRestaurants", 47);
    stats.put("openNow", 34);
    stats.put("closedNow", 13);
    stats.put("averageRating", 4.1);
    stats.put("averageDeliveryTime", 32);
    stats.put("topCuisine", "Italian");
    return stats;
  }
}