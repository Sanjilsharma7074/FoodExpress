package com.orderservice.client;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.Map;
import java.util.HashMap;

@Service
public class DeliveryServiceClient {

  @Autowired
  private RestTemplate restTemplate;

  private static final String DELIVERY_SERVICE_URL = "http://delivery-service";

  public Map<String, Object> assignDelivery(Map<String, Object> deliveryRequest) {
    try {
      String url = DELIVERY_SERVICE_URL + "/deliveries";
      return restTemplate.postForObject(url, deliveryRequest, Map.class);
    } catch (Exception e) {
      System.out.println("Delivery service unavailable: " + e.getMessage());
      return createFailedDeliveryResponse(e.getMessage());
    }
  }

  public Map<String, Object> getDeliveryByOrderId(String orderId) {
    try {
      String url = DELIVERY_SERVICE_URL + "/deliveries/order/" + orderId;
      return restTemplate.getForObject(url, Map.class);
    } catch (Exception e) {
      System.out.println("Delivery service unavailable: " + e.getMessage());
      return null;
    }
  }

  public Map<String, Object> updateDeliveryStatus(Long deliveryId, String status) {
    try {
      String url = DELIVERY_SERVICE_URL + "/deliveries/" + deliveryId + "/status?status=" + status;
      return restTemplate.postForObject(url, null, Map.class);
    } catch (Exception e) {
      System.out.println("Delivery service unavailable: " + e.getMessage());
      return null;
    }
  }

  public Map<String, Object>[] getAllDeliveries() {
    try {
      String url = DELIVERY_SERVICE_URL + "/api/deliveries";
      return restTemplate.getForObject(url, Map[].class);
    } catch (Exception e) {
      System.out.println("Delivery service unavailable: " + e.getMessage());
      return new Map[0];
    }
  }

  public Map<String, Object> getDeliveryStats() {
    try {
      String url = DELIVERY_SERVICE_URL + "/api/delivery-stats";
      return restTemplate.getForObject(url, Map.class);
    } catch (Exception e) {
      System.out.println("Delivery service unavailable: " + e.getMessage());
      return null;
    }
  }

  public Map<String, Object>[] getAvailableDrivers() {
    try {
      String url = DELIVERY_SERVICE_URL + "/api/drivers";
      return restTemplate.getForObject(url, Map[].class);
    } catch (Exception e) {
      System.out.println("Delivery service unavailable: " + e.getMessage());
      return new Map[0];
    }
  }

  private Map<String, Object> createFailedDeliveryResponse(String errorMessage) {
    Map<String, Object> response = new HashMap<>();
    response.put("status", "FAILED");
    response.put("error", errorMessage);
    response.put("timestamp", System.currentTimeMillis());
    return response;
  }
}