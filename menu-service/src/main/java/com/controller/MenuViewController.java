package com.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import java.util.*;

@Controller
public class MenuViewController {

  @GetMapping("/")
  public String home(Model model) {
    model.addAttribute("message", "Welcome to Menu Service!");
    return "index";
  }

  // REST API Endpoints
  @GetMapping("/api/menu-items")
  @ResponseBody
  public List<Map<String, Object>> getAllMenuItems() {
    List<Map<String, Object>> menuItems = new ArrayList<>();

    Map<String, Object> item1 = new HashMap<>();
    item1.put("id", 1);
    item1.put("name", "Margherita Pizza");
    item1.put("description", "Fresh tomatoes, mozzarella cheese, basil");
    item1.put("price", 14.99);
    item1.put("category", "Pizza");
    item1.put("available", true);
    item1.put("preparationTime", 20);
    menuItems.add(item1);

    Map<String, Object> item2 = new HashMap<>();
    item2.put("id", 2);
    item2.put("name", "Chicken Caesar Salad");
    item2.put("description", "Grilled chicken, romaine lettuce, parmesan, croutons");
    item2.put("price", 12.99);
    item2.put("category", "Salad");
    item2.put("available", true);
    item2.put("preparationTime", 15);
    menuItems.add(item2);

    Map<String, Object> item3 = new HashMap<>();
    item3.put("id", 3);
    item3.put("name", "Beef Burger");
    item3.put("description", "Angus beef patty, cheese, lettuce, tomato, pickles");
    item3.put("price", 16.99);
    item3.put("category", "Burger");
    item3.put("available", false);
    item3.put("preparationTime", 25);
    menuItems.add(item3);

    Map<String, Object> item4 = new HashMap<>();
    item4.put("id", 4);
    item4.put("name", "Chocolate Cake");
    item4.put("description", "Rich chocolate cake with vanilla ice cream");
    item4.put("price", 8.99);
    item4.put("category", "Dessert");
    item4.put("available", true);
    item4.put("preparationTime", 10);
    menuItems.add(item4);

    return menuItems;
  }

  @GetMapping("/api/menu-categories")
  @ResponseBody
  public List<Map<String, Object>> getMenuCategories() {
    List<Map<String, Object>> categories = new ArrayList<>();

    Map<String, Object> cat1 = new HashMap<>();
    cat1.put("name", "Pizza");
    cat1.put("itemCount", 8);
    cat1.put("avgPrice", 15.99);
    categories.add(cat1);

    Map<String, Object> cat2 = new HashMap<>();
    cat2.put("name", "Burgers");
    cat2.put("itemCount", 6);
    cat2.put("avgPrice", 18.50);
    categories.add(cat2);

    Map<String, Object> cat3 = new HashMap<>();
    cat3.put("name", "Salads");
    cat3.put("itemCount", 5);
    cat3.put("avgPrice", 11.99);
    categories.add(cat3);

    Map<String, Object> cat4 = new HashMap<>();
    cat4.put("name", "Desserts");
    cat4.put("itemCount", 4);
    cat4.put("avgPrice", 7.99);
    categories.add(cat4);

    return categories;
  }
}