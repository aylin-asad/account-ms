package com.example.account.dto;

public record LoginResponse(String accessToken, String tokenType, long expiresIn) {}