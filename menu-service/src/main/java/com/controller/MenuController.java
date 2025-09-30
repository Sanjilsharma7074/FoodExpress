package com.controller;

import com.dto.MenuItemDto;
import com.entity.MenuItem;
import com.service.MenuService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller // change from @RestController to @Controller
@RequestMapping("/menus")
public class MenuController {

    private final MenuService menuService;

    public MenuController(MenuService menuService) {
        this.menuService = menuService;
    }

    // REST endpoints (keep them for API usage)
    @PostMapping
    @ResponseBody
    public ResponseEntity<MenuItem> addMenuItem(@RequestBody MenuItemDto dto) {
        return ResponseEntity.ok(menuService.addMenuItem(dto));
    }

    @GetMapping("/restaurant/{restaurantId}")
    @ResponseBody
    public ResponseEntity<List<MenuItem>> getMenuByRestaurant(@PathVariable Long restaurantId) {
        return ResponseEntity.ok(menuService.getMenuByRestaurant(restaurantId));
    }

    @PutMapping("/{id}")
    @ResponseBody
    public ResponseEntity<MenuItem> updateMenuItem(@PathVariable Long id, @RequestBody MenuItemDto dto) {
        return ResponseEntity.ok(menuService.updateMenuItem(id, dto));
    }

    @DeleteMapping("/{id}")
    @ResponseBody
    public ResponseEntity<String> deleteMenuItem(@PathVariable Long id) {
        menuService.deleteMenuItem(id);
        return ResponseEntity.ok("Menu item deleted");
    }

    // ------------------ Thymeleaf frontend ------------------

    @GetMapping("/restaurant/{restaurantId}/view")
    public String viewMenuPage(@PathVariable Long restaurantId, Model model) {
        List<MenuItem> menuItems = menuService.getMenuByRestaurant(restaurantId);
        model.addAttribute("menuItems", menuItems); // pass menu items to the template
        model.addAttribute("restaurantId", restaurantId);
        return "menu"; // Thymeleaf template: menu.html
    }
}
