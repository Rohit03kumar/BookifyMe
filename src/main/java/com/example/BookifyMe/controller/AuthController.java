package com.example.BookifyMe.controller;

import com.example.BookifyMe.model.User;
import com.example.BookifyMe.security.JwtService;
import com.example.BookifyMe.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.BookifyMe.dto.RegisterRequest;


import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin
public class AuthController {

    private final UserService userService;
    private final JwtService jwtService;

    public AuthController(UserService userService, JwtService jwtService) {
        this.userService = userService;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {

        User user = userService.register(
                request.getName(),
                request.getEmail(),
                request.getPassword()
        );

        String token = jwtService.generateToken(user.getId());

        return ResponseEntity.ok(Map.of(
                "user", user,
                "token", token,
                "message", "Registration successful"
        ));
    }


    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> body) {
        User user = userService.authenticate(
                body.get("email"),
                body.get("password")
        );

        String token = jwtService.generateToken(user.getId());

        return Map.of(
                "user", user,
                "token", token
        );
    }
}
