package com.example.account.controller;

import com.example.account.dto.*;
import com.example.account.service.AccountService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;
@RestController @RequestMapping("/api/accounts") @SecurityRequirement(name="bearerAuth")
public class AccountController {
    private final AccountService accounts;
    public AccountController(AccountService accounts){this.accounts=accounts;}
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public AccountDto create(Principal p,@Valid @RequestBody CreateAccountRequest r){return accounts.create(p.getName(),r);}
    @GetMapping("/my") public List<AccountDto> my(Principal p){return accounts.my(p.getName());}
    @GetMapping("/by-number/{accountNumber}") public AccountDto byNumber(@PathVariable String accountNumber){return accounts.byNumber(accountNumber);}
}