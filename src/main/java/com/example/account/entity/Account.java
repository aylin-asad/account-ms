package com.example.account.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
@Entity
@Table(name="accounts")
public class Account {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false,unique=true,length=20) private String accountNumber;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=3) private Currency currency;
    @Column(nullable=false,precision=19,scale=2,columnDefinition="numeric(19,2) default 0") private BigDecimal balance;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private AccountStatus status;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="user_id",nullable=false) private User user;
    @Column(nullable=false,updatable=false) private Instant createdAt;
    protected Account(){}
    public Account(String number, Currency currency, User user){
        this.accountNumber=number; this.currency=currency; this.user=user;
        this.balance=BigDecimal.ZERO; this.status=AccountStatus.ACTIVE; this.createdAt=Instant.now();
    }
    public Long getId(){return id;}
    public String getAccountNumber(){return accountNumber;}
    public Currency getCurrency(){return currency;}
    public BigDecimal getBalance(){return balance;}
    public AccountStatus getStatus(){return status;}
    public User getUser(){return user;}
    public Instant getCreatedAt(){return createdAt;}
}