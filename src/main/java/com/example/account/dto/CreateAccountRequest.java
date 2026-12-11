package com.example.account.dto;

import com.example.account.entity.Currency;
import jakarta.validation.constraints.NotNull;
public record CreateAccountRequest(@NotNull Currency currency) {}