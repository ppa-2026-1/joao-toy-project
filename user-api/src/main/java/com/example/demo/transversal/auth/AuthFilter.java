package com.example.demo.transversal.auth;

import java.io.IOException;
import java.util.List;
import org.springframework.lang.NonNull;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.preauth.PreAuthenticatedAuthenticationToken;
import org.springframework.web.filter.OncePerRequestFilter;
import com.example.demo.model.AuthService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class AuthFilter extends OncePerRequestFilter {

    private final AuthService authService;

    public AuthFilter(AuthService authService) {
        this.authService = authService;
    }


    @Override
    protected void doFilterInternal(
    @NonNull HttpServletRequest request, 
    @NonNull HttpServletResponse response, 
    @NonNull FilterChain filterChain)
        throws ServletException, IOException {

        var authString = request.getHeader("Authorization");

        if (authString != null && authString.startsWith("Bearer ")) {
            var token = authString.substring(7).trim();
            
            try {
                var userHandle = authService.validateToken(token);

                if (userHandle != null) {
                    var authorities = List.of(new SimpleGrantedAuthority("ROLE_USER"));
                    var authentication = new PreAuthenticatedAuthenticationToken(userHandle, null, authorities);
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            } catch (Exception e) {
                SecurityContextHolder.clearContext();
            }
        }

        filterChain.doFilter(request, response);
    }
}