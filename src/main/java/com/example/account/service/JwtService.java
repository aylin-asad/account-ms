package com.example.account.service;

import com.example.account.entity.User;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
@Service
public class JwtService {
    private final SecretKey key;
    private final long expiresIn;
    public JwtService(@Value("${jwt.secret}") String secret,@Value("${jwt.expires-in}") long expiresIn){
        this.key=Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)); this.expiresIn=expiresIn;
    }
    public String generate(User user){
        Instant now=Instant.now();
        return Jwts.builder().subject(user.getEmail()).claim("userId",user.getId())
            .claim("role",user.getRole().name()).issuedAt(Date.from(now))
            .expiration(Date.from(now.plusSeconds(expiresIn))).signWith(key,Jwts.SIG.HS256).compact();
    }
    public Claims parse(String token){
        Claims claims=Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
        if(claims.getSubject()==null || claims.getExpiration()==null || claims.get("userId")==null)
            throw new JwtException("Invalid claims");
        return claims;
    }
    public long getExpiresIn(){return expiresIn;}
}