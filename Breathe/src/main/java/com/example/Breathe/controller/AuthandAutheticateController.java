package com.example.Breathe.controller;

import com.example.Breathe.DTOS.AuthResponse;
import com.example.Breathe.DTOS.LoginRequest;
import com.example.Breathe.DTOS.RefreshRequest;
import com.example.Breathe.DTOS.RegisterRequest;
import com.example.Breathe.service.AuthService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
//specific controller for auhentication part
@RequestMapping("/breathe/auth")
@AllArgsConstructor
public class AuthandAutheticateController {
    private final AuthService authService;

    //Map<String, String> as a quick, one-off JSON wrapper so you don't have to create a dedicated response DTO class just for "message".
    //But Maps have no compile-time schema—if you later want userId or email need to create DTO
    //@Valid runs Bean Validation constraints before the method body executes.
    //DTO + validation: @RequestBody RegisterRequest req deserializes the incoming JSON
    @PostMapping("/register")
    public ResponseEntity<Map<String,String>> register(@Valid @RequestBody RegisterRequest req) {
        authService.register(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", "User registered"));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest req) {
        return ResponseEntity.ok(authService.login(req));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(@Valid @RequestBody RefreshRequest req) {
        return ResponseEntity.ok(authService.refresh(req.getRefreshToken()));
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String,String>> logout(@Valid @RequestBody RefreshRequest req) {
        authService.logout(req.getRefreshToken());
        return ResponseEntity.ok(Map.of("message", "Logged out"));
    }
}
