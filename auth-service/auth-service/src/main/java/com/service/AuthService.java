package com.service;

import com.dto.AuthResponse;
import com.dto.LoginRequest;
import com.dto.SignupRequest;
import com.dto.SignupForm;
import com.entity.AppUser;
import com.exception.UserAlreadyExistsException;
import com.repository.UserRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class AuthService {

    private final UserRepository userRepository;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public AppUser registerUser(SignupForm signupForm) {
        if (userRepository.existsByEmail(signupForm.getEmail())) {
            throw new UserAlreadyExistsException("Email already exists: " + signupForm.getEmail());
        }

        AppUser user = new AppUser();
        user.setFirstName(signupForm.getFirstName());
        user.setLastName(signupForm.getLastName());
        user.setEmail(signupForm.getEmail());
        user.setPassword(signupForm.getPassword()); // In production, use password encoder
        user.setPhone(signupForm.getPhone());
        user.setAddress(signupForm.getAddress());
        user.setRole(signupForm.getRole() != null ? signupForm.getRole() : "USER");

        return userRepository.save(user);
    }

    public AppUser authenticateUser(String email, String password) {
        AppUser user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Invalid email or password"));

        if (!user.getPassword().equals(password)) {
            throw new RuntimeException("Invalid email or password");
        }

        if (!user.isActive()) {
            throw new RuntimeException("Account is deactivated. Please contact support.");
        }

        return user;
    }

    public AppUser updateProfile(AppUser updatedUser) {
        AppUser existingUser = userRepository.findById(updatedUser.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        existingUser.setFirstName(updatedUser.getFirstName());
        existingUser.setLastName(updatedUser.getLastName());
        existingUser.setPhone(updatedUser.getPhone());
        existingUser.setAddress(updatedUser.getAddress());

        return userRepository.save(existingUser);
    }

    public List<Map<String, Object>> getAllUsersData() {
        List<AppUser> users = userRepository.findAll();
        List<Map<String, Object>> userData = new ArrayList<>();

        for (AppUser user : users) {
            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("id", user.getId());
            userInfo.put("name", user.getFirstName() + " " + user.getLastName());
            userInfo.put("email", user.getEmail());
            userInfo.put("phone", user.getPhone());
            userInfo.put("role", user.getRole());
            userInfo.put("createdAt", user.getCreatedAt().toString());
            userInfo.put("active", user.isActive());
            userData.add(userInfo);
        }

        return userData;
    }

    public Map<String, Object> getUserById(Long id) {
        AppUser user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("firstName", user.getFirstName());
        userInfo.put("lastName", user.getLastName());
        userInfo.put("email", user.getEmail());
        userInfo.put("phone", user.getPhone());
        userInfo.put("address", user.getAddress());
        userInfo.put("role", user.getRole());
        userInfo.put("active", user.isActive());

        return userInfo;
    }

    public Map<String, Object> getAuthStats() {
        long totalUsers = userRepository.count();
        long activeUsers = userRepository.findByActiveTrue().size();

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", totalUsers);
        stats.put("activeUsers", activeUsers);
        stats.put("inactiveUsers", totalUsers - activeUsers);
        stats.put("adminUsers", userRepository.findByRole("ADMIN").size());
        stats.put("regularUsers", userRepository.findByRole("USER").size());
        stats.put("lastUpdated", LocalDateTime.now().toString());

        return stats;
    }

    // Legacy methods for backward compatibility
    public void signup(SignupRequest request) {
        SignupForm form = new SignupForm();
        form.setEmail(request.getEmail());
        form.setPassword(request.getPassword());
        form.setRole(request.getRole());
        form.setFirstName("User"); // Default values
        form.setLastName("Name");
        form.setPhone("N/A");

        registerUser(form);
    }

    public AuthResponse login(LoginRequest request) {
        try {
            authenticateUser(request.getEmail(), request.getPassword());
            return new AuthResponse("login-successful", "authenticated");
        } catch (RuntimeException e) {
            throw e;
        }
    }
}
