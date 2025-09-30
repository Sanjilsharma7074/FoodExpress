package com.controller;

import com.dto.UserDto;
import com.entity.UserProfile;
import com.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<UserProfile> createUser(@RequestBody UserDto dto) {
        return ResponseEntity.ok(userService.createUserProfile(dto));
    }

    @GetMapping("/{email}")
    public ResponseEntity<UserProfile> getUser(@PathVariable String email) {
        return userService.getUserByEmail(email)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{email}")
    public ResponseEntity<UserProfile> updateUser(@PathVariable String email, @RequestBody UserDto dto) {
        return ResponseEntity.ok(userService.updateUserProfile(email, dto));
    }
}
