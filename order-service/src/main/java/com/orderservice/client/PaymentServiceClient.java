package com.orderservice.client;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.Map;
import java.util.HashMap;

@Service
public class PaymentServiceClient {

  @Autowired
  private RestTemplate restTemplate;

  private static final String PAYMENT_SERVICE_URL = "http://payment-service";

  public Map<String, Object> processPayment(Map<String, Object> paymentRequest) {
    try {
      String url = PAYMENT_SERVICE_URL + "/payments";
      return restTemplate.postForObject(url, paymentRequest, Map.class);
    } catch (Exception e) {
      System.out.println("Payment service unavailable: " + e.getMessage());
      return createFailedPaymentResponse(e.getMessage());
    }
  }

  public Map<String, Object> getPaymentByOrderId(String orderId) {
    try {
      String url = PAYMENT_SERVICE_URL + "/payments/order/" + orderId;
      return restTemplate.getForObject(url, Map.class);
    } catch (Exception e) {
      System.out.println("Payment service unavailable: " + e.getMessage());
      return null;
    }
  }

  public Map<String, Object> updatePaymentStatus(Long paymentId, String status) {
    try {
      String url = PAYMENT_SERVICE_URL + "/payments/" + paymentId + "/status?status=" + status;
      return restTemplate.postForObject(url, null, Map.class);
    } catch (Exception e) {
      System.out.println("Payment service unavailable: " + e.getMessage());
      return null;
    }
  }

  public Map<String, Object>[] getUserPayments(String userEmail) {
    try {
      String url = PAYMENT_SERVICE_URL + "/payments/user/" + userEmail;
      return restTemplate.getForObject(url, Map[].class);
    } catch (Exception e) {
      System.out.println("Payment service unavailable: " + e.getMessage());
      return new Map[0];
    }
  }

  public Map<String, Object> getPaymentStats() {
    try {
      String url = PAYMENT_SERVICE_URL + "/api/payment-stats";
      return restTemplate.getForObject(url, Map.class);
    } catch (Exception e) {
      System.out.println("Payment service unavailable: " + e.getMessage());
      return null;
    }
  }

  private Map<String, Object> createFailedPaymentResponse(String errorMessage) {
    Map<String, Object> response = new HashMap<>();
    response.put("status", "FAILED");
    response.put("error", errorMessage);
    response.put("timestamp", System.currentTimeMillis());
    return response;
  }
}