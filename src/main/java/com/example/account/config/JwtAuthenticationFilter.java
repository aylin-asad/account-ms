package com.example.account.config;

import com.example.account.service.JwtService;
import com.example.account.entity.Role;
import io.jsonwebtoken.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.List;
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtService jwt;
    private final SecurityErrorHandler errors;
    public JwtAuthenticationFilter(JwtService jwt,SecurityErrorHandler errors){this.jwt=jwt;this.errors=errors;}
    @Override protected boolean shouldNotFilter(HttpServletRequest req) {
        String p=req.getServletPath();
        return p.startsWith("/api/auth/") || p.startsWith("/swagger-ui/") || p.equals("/swagger-ui.html") || p.startsWith("/v3/api-docs");
    }
    @Override protected void doFilterInternal(HttpServletRequest req,HttpServletResponse res,FilterChain chain)
            throws ServletException,IOException {
        String header=req.getHeader("Authorization");
        if(header!=null && header.startsWith("Bearer ")){
            try {
                Claims claims=jwt.parse(header.substring(7));
                Role role=Role.valueOf(claims.get("role",String.class));
                var auth=new UsernamePasswordAuthenticationToken(claims.getSubject(),null,List.of(new SimpleGrantedAuthority("ROLE_"+role.name())));
                SecurityContextHolder.getContext().setAuthentication(auth);
            } catch(JwtException | IllegalArgumentException | NullPointerException ex){
                SecurityContextHolder.clearContext();
                errors.commence(req,res,new BadCredentialsException("Invalid token",ex));
                return;
            }
        }
        chain.doFilter(req,res);
    }
}