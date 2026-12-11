package com.example.account.service;

import com.example.account.dto.*;
import com.example.account.entity.Account;
import com.example.account.repository.AccountRepository;
import com.example.account.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.security.SecureRandom;
import java.util.List;
@Service
public class AccountService {
    private final AccountRepository accounts; private final UserService users;
    private final SecureRandom random=new SecureRandom();
    public AccountService(AccountRepository accounts,UserService users){this.accounts=accounts;this.users=users;}
    @Transactional public AccountDto create(String email,CreateAccountRequest r){
        String number;
        do {
            StringBuilder b=new StringBuilder("AZ");
            for(int i=0;i<16;i++) b.append(random.nextInt(10));
            number=b.toString();
        } while(accounts.existsByAccountNumber(number));
        return AccountDto.from(accounts.save(new Account(number,r.currency(),users.requireUser(email))));
    }
    @Transactional(readOnly=true) public List<AccountDto> my(String email){
        return accounts.findByUserIdOrderByIdAsc(users.requireUser(email).getId()).stream().map(AccountDto::from).toList();
    }
    @Transactional(readOnly=true) public AccountDto byNumber(String number){
        return accounts.findByAccountNumber(number).map(AccountDto::from)
            .orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Hesab tapılmadı: "+number));
    }
}