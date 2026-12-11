package com.example.account.service;

import com.example.account.dto.UserDto;
import com.example.account.entity.User;
import com.example.account.repository.UserRepository;
import com.example.account.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
@Service
public class UserService {
    private final UserRepository users;
    public UserService(UserRepository users){this.users=users;}
    public User requireUser(String email){return users.findByEmail(email).orElseThrow(()->new ApiException(HttpStatus.UNAUTHORIZED,"İstifadəçi tapılmadı"));}
    @Transactional(readOnly=true) public UserDto me(String email){return UserDto.from(requireUser(email));}
    @Transactional(readOnly=true) public List<UserDto> all(){return users.findAll().stream().map(UserDto::from).toList();}
}