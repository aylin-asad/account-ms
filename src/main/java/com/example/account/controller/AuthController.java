package com.example.account.controller;

import com.example.account.dto.*;
import com.example.account.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService auth;
    public AuthController(AuthService auth){this.auth=auth;}
    @PostMapping("/register") @ResponseStatus(HttpStatus.CREATED)
    public UserDto register(@Valid @RequestBody RegisterRequest r){return auth.register(r);}
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest r){return auth.login(r);}
}