package com.controller;

import com.dto.LoginForm;
import com.dto.SignupForm;
import com.entity.AppUser;
import com.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.servlet.http.HttpSession;
import java.util.*;

@Controller
public class AuthViewController {

  @Autowired
  private AuthService authService;

  @GetMapping("/")
  public String home(Model model, HttpSession session) {
    AppUser user = (AppUser) session.getAttribute("user");
    if (user != null) {
      return "redirect:/dashboard";
    }
    model.addAttribute("message", "Welcome to FoodieExpress Authentication");
    return "index";
  }

  @GetMapping("/login")
  public String loginPage(Model model) {
    model.addAttribute("loginForm", new LoginForm());
    return "login";
  }

  @PostMapping("/login")
  public String processLogin(@ModelAttribute LoginForm loginForm,
      RedirectAttributes redirectAttributes,
      HttpSession session) {
    try {
      AppUser user = authService.authenticateUser(loginForm.getEmail(), loginForm.getPassword());
      session.setAttribute("user", user);
      redirectAttributes.addFlashAttribute("successMessage", "Welcome back, " + user.getFirstName() + "!");
      return "redirect:/dashboard";
    } catch (RuntimeException e) {
      redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
      return "redirect:/login";
    }
  }

  @GetMapping("/signup")
  public String signupPage(Model model) {
    model.addAttribute("signupForm", new SignupForm());
    return "signup";
  }

  @PostMapping("/signup")
  public String processSignup(@ModelAttribute SignupForm signupForm,
      RedirectAttributes redirectAttributes,
      HttpSession session) {
    try {
      // Validate passwords match
      if (!signupForm.getPassword().equals(signupForm.getConfirmPassword())) {
        redirectAttributes.addFlashAttribute("errorMessage", "Passwords do not match!");
        return "redirect:/signup";
      }

      AppUser user = authService.registerUser(signupForm);
      session.setAttribute("user", user);
      redirectAttributes.addFlashAttribute("successMessage",
          "Account created successfully! Welcome, " + user.getFirstName() + "!");
      return "redirect:/dashboard";
    } catch (RuntimeException e) {
      redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
      return "redirect:/signup";
    }
  }

  @GetMapping("/dashboard")
  public String dashboard(Model model, HttpSession session) {
    AppUser user = (AppUser) session.getAttribute("user");
    if (user == null) {
      return "redirect:/login";
    }
    model.addAttribute("user", user);
    return "dashboard";
  }

  @GetMapping("/profile")
  public String profile(Model model, HttpSession session) {
    AppUser user = (AppUser) session.getAttribute("user");
    if (user == null) {
      return "redirect:/login";
    }
    model.addAttribute("user", user);
    return "profile";
  }

  @PostMapping("/profile/update")
  public String updateProfile(@ModelAttribute AppUser updatedUser,
      HttpSession session,
      RedirectAttributes redirectAttributes) {
    AppUser currentUser = (AppUser) session.getAttribute("user");
    if (currentUser == null) {
      return "redirect:/login";
    }

    try {
      updatedUser.setId(currentUser.getId());
      AppUser user = authService.updateProfile(updatedUser);
      session.setAttribute("user", user);
      redirectAttributes.addFlashAttribute("successMessage", "Profile updated successfully!");
    } catch (RuntimeException e) {
      redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
    }
    return "redirect:/profile";
  }

  @GetMapping("/logout")
  public String logout(HttpSession session, RedirectAttributes redirectAttributes) {
    session.invalidate();
    redirectAttributes.addFlashAttribute("successMessage", "Logged out successfully!");
    return "redirect:/";
  }

  @GetMapping("/orders-redirect")
  public String ordersRedirect(Model model, HttpSession session) {
    AppUser user = (AppUser) session.getAttribute("user");
    if (user == null) {
      return "redirect:/login";
    }
    model.addAttribute("user", user);
    return "redirect-orders";
  }

  // REST API Endpoints for other services
  @GetMapping("/api/users")
  @ResponseBody
  public List<Map<String, Object>> getAllUsers() {
    return authService.getAllUsersData();
  }

  @GetMapping("/api/users/{id}")
  @ResponseBody
  public Map<String, Object> getUserById(@PathVariable Long id) {
    return authService.getUserById(id);
  }

  @GetMapping("/api/auth-stats")
  @ResponseBody
  public Map<String, Object> getAuthStats() {
    return authService.getAuthStats();
  }
}