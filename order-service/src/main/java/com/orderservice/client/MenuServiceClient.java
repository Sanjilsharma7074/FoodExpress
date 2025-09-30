package com.orderservice.client;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.Map;

@Service
public class MenuServiceClient {

  @Autowired
  private RestTemplate restTemplate;

  private static final String MENU_SERVICE_URL = "http://menu-service";

  public Map<String, Object>[] getMenuByRestaurant(Long restaurantId) {
    try {
      String url = MENU_SERVICE_URL + "/menus/restaurant/" + restaurantId;
      return restTemplate.getForObject(url, Map[].class);
    } catch (Exception e) {
      System.out.println("Menu service unavailable: " + e.getMessage());
      return new Map[0];
    }
  }

  public Map<String, Object> getMenuItemById(Long menuItemId) {
    try {
      String url = MENU_SERVICE_URL + "/menus/" + menuItemId;
      return restTemplate.getForObject(url, Map.class);
    } catch (Exception e) {
      System.out.println("Menu service unavailable: " + e.getMessage());
      return null;
    }
  }

  public Map<String, Object>[] getAllMenuItems() {
    try {
      String url = MENU_SERVICE_URL + "/api/menu-items";
      return restTemplate.getForObject(url, Map[].class);
    } catch (Exception e) {
      System.out.println("Menu service unavailable: " + e.getMessage());
      return new Map[0];
    }
  }

  public Map<String, Object> getMenuStats() {
    try {
      String url = MENU_SERVICE_URL + "/api/menu-stats";
      return restTemplate.getForObject(url, Map.class);
    } catch (Exception e) {
      System.out.println("Menu service unavailable: " + e.getMessage());
      return null;
    }
  }

  public boolean validateMenuItem(Long menuItemId) {
    try {
      Map<String, Object> menuItem = getMenuItemById(menuItemId);
      return menuItem != null && (Boolean) menuItem.getOrDefault("available", false);
    } catch (Exception e) {
      return false;
    }
  }
}