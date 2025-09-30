package com.orderservice.client;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.Map;

@Service
public class RestaurantServiceClient {

  @Autowired
  private RestTemplate restTemplate;

  private static final String RESTAURANT_SERVICE_URL = "http://restaurant-service";

  public Map<String, Object> getRestaurantById(Long restaurantId) {
    try {
      String url = RESTAURANT_SERVICE_URL + "/restaurants/" + restaurantId;
      return restTemplate.getForObject(url, Map.class);
    } catch (Exception e) {
      System.out.println("Restaurant service unavailable: " + e.getMessage());
      return null;
    }
  }

  public Map<String, Object>[] getAllRestaurants() {
    try {
      String url = RESTAURANT_SERVICE_URL + "/api/restaurants";
      return restTemplate.getForObject(url, Map[].class);
    } catch (Exception e) {
      System.out.println("Restaurant service unavailable: " + e.getMessage());
      return new Map[0];
    }
  }

  public Map<String, Object> getRestaurantStats() {
    try {
      String url = RESTAURANT_SERVICE_URL + "/api/restaurant-stats";
      return restTemplate.getForObject(url, Map.class);
    } catch (Exception e) {
      System.out.println("Restaurant service unavailable: " + e.getMessage());
      return null;
    }
  }

  public boolean validateRestaurant(Long restaurantId) {
    try {
      Map<String, Object> restaurant = getRestaurantById(restaurantId);
      return restaurant != null;
    } catch (Exception e) {
      return false;
    }
  }
}