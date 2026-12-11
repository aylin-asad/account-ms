package com.example.account.controller;

import com.example.account.dto.UserDto;
import com.example.account.service.UserService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;
@RestController @RequestMapping("/api/users") @SecurityRequirement(name="bearerAuth")
public class UserController {
    private final UserService users;
    public UserController(UserService users){this.users=users;}
    @GetMapping("/me") public UserDto me(Principal p){return users.me(p.getName());}
    @GetMapping public List<UserDto> all(){return users.all();}
}