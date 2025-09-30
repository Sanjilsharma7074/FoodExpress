package com.controller;

import com.service.RestaurantServiceClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import java.util.*;

@Controller
public class DeliveryViewController {

  @Autowired
  private RestaurantServiceClient restaurantServiceClient;

  @GetMapping("/")
  public String home(Model model) {
    model.addAttribute("message", "Welcome to Delivery Service!");
    return "index";
  }

  // REST API Endpoints
  @GetMapping("/api/deliveries")
  @ResponseBody
  public List<Map<String, Object>> getAllDeliveries() {
    List<Map<String, Object>> deliveries = new ArrayList<>();

    Map<String, Object> delivery1 = new HashMap<>();
    delivery1.put("id", 1);
    delivery1.put("orderId", "ORD-001");
    delivery1.put("driverId", 101);
    delivery1.put("driverName", "Alex Johnson");
    delivery1.put("customerAddress", "123 Main St, Apt 4B");
    delivery1.put("restaurantName", "Mario's Italian Kitchen");
    delivery1.put("status", "In Transit");
    delivery1.put("estimatedTime", "15 minutes");
    delivery1.put("assignedAt", "2024-01-15 12:45:30");
    delivery1.put("totalDistance", "2.5 km");
    deliveries.add(delivery1);

    Map<String, Object> delivery2 = new HashMap<>();
    delivery2.put("id", 2);
    delivery2.put("orderId", "ORD-002");
    delivery2.put("driverId", 102);
    delivery2.put("driverName", "Sarah Miller");
    delivery2.put("customerAddress", "456 Oak Ave, Suite 12");
    delivery2.put("restaurantName", "Dragon Palace");
    delivery2.put("status", "Delivered");
    delivery2.put("estimatedTime", "Completed");
    delivery2.put("assignedAt", "2024-01-15 11:30:15");
    delivery2.put("totalDistance", "3.2 km");
    deliveries.add(delivery2);

    Map<String, Object> delivery3 = new HashMap<>();
    delivery3.put("id", 3);
    delivery3.put("orderId", "ORD-003");
    delivery3.put("driverId", 103);
    delivery3.put("driverName", "Mike Chen");
    delivery3.put("customerAddress", "789 Pine Rd, House 15");
    delivery3.put("restaurantName", "Burger Haven");
    delivery3.put("status", "Assigned");
    delivery3.put("estimatedTime", "25 minutes");
    delivery3.put("assignedAt", "2024-01-15 13:15:45");
    delivery3.put("totalDistance", "4.1 km");
    deliveries.add(delivery3);

    return deliveries;
  }

  @GetMapping("/api/drivers")
  @ResponseBody
  public List<Map<String, Object>> getAllDrivers() {
    List<Map<String, Object>> drivers = new ArrayList<>();

    Map<String, Object> driver1 = new HashMap<>();
    driver1.put("id", 101);
    driver1.put("name", "Alex Johnson");
    driver1.put("phone", "+1-555-1001");
    driver1.put("vehicle", "Motorcycle - Honda CBR");
    driver1.put("rating", 4.8);
    driver1.put("status", "On Delivery");
    driver1.put("totalDeliveries", 1247);
    driver1.put("joinedDate", "2023-03-15");
    drivers.add(driver1);

    Map<String, Object> driver2 = new HashMap<>();
    driver2.put("id", 102);
    driver2.put("name", "Sarah Miller");
    driver2.put("phone", "+1-555-1002");
    driver2.put("vehicle", "Car - Toyota Camry");
    driver2.put("rating", 4.6);
    driver2.put("status", "Available");
    driver2.put("totalDeliveries", 892);
    driver2.put("joinedDate", "2023-05-20");
    drivers.add(driver2);

    Map<String, Object> driver3 = new HashMap<>();
    driver3.put("id", 103);
    driver3.put("name", "Mike Chen");
    driver3.put("phone", "+1-555-1003");
    driver3.put("vehicle", "Bicycle - Trek Mountain");
    driver3.put("rating", 4.9);
    driver3.put("status", "Assigned");
    driver3.put("totalDeliveries", 1456);
    driver3.put("joinedDate", "2023-01-10");
    drivers.add(driver3);

    return drivers;
  }

  @GetMapping("/api/delivery-stats")
  @ResponseBody
  public Map<String, Object> getDeliveryStats() {
    Map<String, Object> stats = new HashMap<>();
    stats.put("totalDeliveries", 15847);
    stats.put("activeDeliveries", 23);
    stats.put("availableDrivers", 12);
    stats.put("busyDrivers", 8);
    stats.put("averageDeliveryTime", 28.5);
    stats.put("onTimeDeliveryRate", 94.2);
    return stats;
  }

  // Inter-service communication endpoint
  @GetMapping("/api/delivery-restaurant-overview")
  @ResponseBody
  public Map<String, Object> getDeliveryRestaurantOverview() {
    Map<String, Object> overview = new HashMap<>();

    // Get delivery stats from this service
    Map<String, Object> deliveryStats = getDeliveryStats();
    overview.put("deliveryStats", deliveryStats);

    // Get restaurant data from restaurant service
    Map<String, Object>[] restaurants = restaurantServiceClient.getRestaurants();
    overview.put("partneredRestaurants", restaurants);

    // Get restaurant stats from restaurant service
    Map<String, Object> restaurantStats = restaurantServiceClient.getRestaurantStats();
    overview.put("restaurantStats", restaurantStats);

    overview.put("serviceInteraction", "Delivery Service successfully communicated with Restaurant Service");
    overview.put("timestamp", new Date().toString());

    return overview;
  }
}