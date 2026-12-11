package com.example.account;

import com.example.account.repository.UserRepository;
import com.example.account.entity.Role;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties={
    "spring.datasource.url=jdbc:h2:mem:accounttest;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.sql.init.mode=never", "jwt.secret=test-secret-that-is-at-least-32-bytes-long"})
@AutoConfigureMockMvc
class AccountSecurityTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired UserRepository users;
    @Autowired PasswordEncoder encoder;
    @Autowired JdbcTemplate jdbc;
    private String login(String email) throws Exception {
        var result=mvc.perform(post("/api/auth/login").contentType("application/json")
            .content("{\"email\":\""+email+"\",\"password\":\"Password123!\"}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.expiresIn").value(3600)).andReturn();
        return mapper.readTree(result.getResponse().getContentAsString()).get("accessToken").asText();
    }
    @Test void registrationJwtAccountAndRoles() throws Exception {
        mvc.perform(post("/api/auth/register").contentType("application/json")
            .content("""
                {"firstName":"Test","lastName":"User","email":"test@example.com","password":"Password123!"}
                """)).andExpect(status().isCreated()).andExpect(jsonPath("$.password").doesNotExist())
            .andExpect(jsonPath("$.role").value("USER"));
        var user=users.findByEmail("test@example.com").orElseThrow();
        assertTrue(encoder.matches("Password123!",user.getPassword()));
        assertNotEquals("Password123!",user.getPassword());
        String token=login("test@example.com");
        mvc.perform(get("/api/accounts/my")).andExpect(status().isUnauthorized()).andExpect(jsonPath("$.status").value(401));
        mvc.perform(get("/api/accounts/my").header("Authorization","Bearer invalid")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/users").header("Authorization","Bearer "+token)).andExpect(status().isForbidden()).andExpect(jsonPath("$.status").value(403));
        mvc.perform(get("/api/users/me").header("Authorization","Bearer "+token)).andExpect(status().isOk()).andExpect(jsonPath("$.email").value("test@example.com"));
        var result=mvc.perform(post("/api/accounts").header("Authorization","Bearer "+token)
            .contentType("application/json").content("{\"currency\":\"AZN\"}"))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.status").value("ACTIVE")).andReturn();
        String number=mapper.readTree(result.getResponse().getContentAsString()).get("accountNumber").asText();
        assertTrue(number.matches("AZ[0-9]{16}"));
        mvc.perform(get("/api/accounts/by-number/{number}",number).header("Authorization","Bearer "+token))
            .andExpect(status().isOk()).andExpect(jsonPath("$.accountNumber").value(number));
        mvc.perform(get("/api/accounts/my").header("Authorization","Bearer "+token)).andExpect(status().isOk()).andExpect(jsonPath("$[0].accountNumber").value(number));
        mvc.perform(get("/api/accounts/by-number/unknown").header("Authorization","Bearer "+token)).andExpect(status().isNotFound());
        jdbc.update("update users set role='ADMIN' where email=?","test@example.com");
        String admin=login("test@example.com");
        mvc.perform(get("/api/users").header("Authorization","Bearer "+admin)).andExpect(status().isOk()).andExpect(jsonPath("$[0].password").doesNotExist());
    }
}