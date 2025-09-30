package com.orderservice.client;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.Map;

@Service
public class UserServiceClient {

  @Autowired
  private RestTemplate restTemplate;

  private static final String USER_SERVICE_URL = "http://user-service";

  public Map<String, Object> getUserById(Long userId) {
    try {
      String url = USER_SERVICE_URL + "/api/users/" + userId;
      return restTemplate.getForObject(url, Map.class);
    } catch (Exception e) {
      System.out.println("User service unavailable: " + e.getMessage());
      return null;
    }
  }

  public Map<String, Object>[] getAllUsers() {
    try {
      String url = USER_SERVICE_URL + "/api/users";
      return restTemplate.getForObject(url, Map[].class);
    } catch (Exception e) {
      System.out.println("User service unavailable: " + e.getMessage());
      return new Map[0];
    }
  }

  public Map<String, Object> getUserStats() {
    try {
      String url = USER_SERVICE_URL + "/api/user-stats";
      return restTemplate.getForObject(url, Map.class);
    } catch (Exception e) {
      System.out.println("User service unavailable: " + e.getMessage());
      return null;
    }
  }

  public boolean validateUser(Long userId) {
    try {
      Map<String, Object> user = getUserById(userId);
      return user != null;
    } catch (Exception e) {
      return false;
    }
  }
}