package com.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.Map;

@Service
public class AuthServiceClient {

    @Autowired
    private RestTemplate restTemplate;

    private static final String AUTH_SERVICE_URL = "http://auth-service";

    public boolean validateUser(String token) {
        try {
            String url = AUTH_SERVICE_URL + "/api/auth-sessions";
            Map<String, Object>[] sessions = restTemplate.getForObject(url, Map[].class);
            return sessions != null && sessions.length > 0;
        } catch (Exception e) {
            System.out.println("Auth service unavailable: " + e.getMessage());
            return false;
        }
    }

    public Map<String, Object> getAuthStats() {
        try {
            String url = AUTH_SERVICE_URL + "/api/auth-stats";
            return restTemplate.getForObject(url, Map.class);
        } catch (Exception e) {
            System.out.println("Auth service unavailable: " + e.getMessage());
            return null;
        }
    }
}