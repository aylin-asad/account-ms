package com.example.account.dto;

import com.example.account.entity.*;
import java.math.BigDecimal;
import java.time.Instant;
public record AccountDto(Long id,String accountNumber,Currency currency,BigDecimal balance,AccountStatus status,Long userId,Instant createdAt) {
    public static AccountDto from(Account a) {
        return new AccountDto(a.getId(),a.getAccountNumber(),a.getCurrency(),a.getBalance(),a.getStatus(),a.getUser().getId(),a.getCreatedAt());
    }
}