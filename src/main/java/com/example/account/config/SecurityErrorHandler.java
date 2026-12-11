package com.example.account.config;

import com.example.account.exception.ApiError;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.time.Instant;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
@Component
public class SecurityErrorHandler implements AuthenticationEntryPoint, AccessDeniedHandler {
    private final ObjectMapper mapper;
    public SecurityErrorHandler(ObjectMapper mapper){this.mapper=mapper;}
    @Override public void commence(HttpServletRequest req,HttpServletResponse res,AuthenticationException ex) throws IOException {
        write(req,res,401,"Token yoxdur və ya etibarsızdır");
    }
    @Override public void handle(HttpServletRequest req,HttpServletResponse res,AccessDeniedException ex) throws IOException {
        write(req,res,403,"İcazə yoxdur");
    }
    private void write(HttpServletRequest req,HttpServletResponse res,int status,String message) throws IOException {
        res.setStatus(status); res.setContentType("application/json"); res.setCharacterEncoding("UTF-8");
        mapper.writeValue(res.getOutputStream(),new ApiError(status,message,Instant.now(),req.getRequestURI()));
    }
}