package com.wisdom.ashtavakra.controller;

import com.wisdom.ashtavakra.dto.AuthRequest;
import com.wisdom.ashtavakra.dto.AuthResponse;
import com.wisdom.ashtavakra.dto.RegisterRequest;
import com.wisdom.ashtavakra.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest request) {
        try {
            return ResponseEntity.ok(authService.register(request));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new AuthResponse("❌ " + e.getMessage(), null, null));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest request) {
        try {
            return ResponseEntity.ok(authService.login(request));
        } catch (Exception e) {
            return ResponseEntity.status(401).body(new AuthResponse("❌ Invalid credentials", null, null));
        }
    }
}
