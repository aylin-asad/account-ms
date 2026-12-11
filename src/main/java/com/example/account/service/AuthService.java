package com.example.account.service;

import com.example.account.dto.*;
import com.example.account.repository.UserRepository;
import com.example.account.entity.User;
import com.example.account.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Locale;
import java.nio.charset.StandardCharsets;
@Service
public class AuthService {
    private final UserRepository users; private final PasswordEncoder encoder; private final JwtService jwt;
    public AuthService(UserRepository users,PasswordEncoder encoder,JwtService jwt){this.users=users;this.encoder=encoder;this.jwt=jwt;}
    @Transactional public UserDto register(RegisterRequest r){
        String email=r.email().trim().toLowerCase(Locale.ROOT);
        if(users.existsByEmail(email)) throw new ApiException(HttpStatus.CONFLICT,"Email artıq mövcuddur");
        if(r.password().getBytes(StandardCharsets.UTF_8).length>72) throw new ApiException(HttpStatus.BAD_REQUEST,"Password exceeds 72 bytes");
        return UserDto.from(users.save(new User(r.firstName(),r.lastName(),email,encoder.encode(r.password()))));
    }
    @Transactional(readOnly=true) public LoginResponse login(LoginRequest r){
        User user=users.findByEmail(r.email().trim().toLowerCase(Locale.ROOT))
            .orElseThrow(()->new ApiException(HttpStatus.UNAUTHORIZED,"Email və ya şifrə yanlışdır"));
        if(r.password().getBytes(StandardCharsets.UTF_8).length>72 || !encoder.matches(r.password(),user.getPassword()))
            throw new ApiException(HttpStatus.UNAUTHORIZED,"Email və ya şifrə yanlışdır");
        return new LoginResponse(jwt.generate(user),"Bearer",jwt.getExpiresIn());
    }
}