// be-rebike/src/main/java/com/doaibu/rebikeapi/security/JwtAuthFilter.java
package com.doaibu.rebikeapi.security;

import com.doaibu.rebikeapi.service.impl.UserDetailsServiceImpl;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@RequiredArgsConstructor
@Component
public class JwtAuthFilter extends OncePerRequestFilter {
    private final JwtUtil jwtUtil;
    private final UserDetailsServiceImpl userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        System.out.println("DEBUG JwtAuthFilter: Request URI: " + request.getRequestURI()); // Tambahkan ini

        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            System.out.println("DEBUG JwtAuthFilter: Token extracted: " + token.substring(0, Math.min(token.length(), 20)) + "..."); // Tambahkan ini

            String username = jwtUtil.extractUsername(token);
            System.out.println("DEBUG JwtAuthFilter: Username extracted: " + username); // Tambahkan ini

            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) { // Pastikan belum ada autentikasi
                if (jwtUtil.validateToken(token)) {
                    System.out.println("DEBUG JwtAuthFilter: Token is VALID for username: " + username); // Tambahkan ini
                    UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                    UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                            userDetails, // Gunakan userDetails di sini
                            null,
                            userDetails.getAuthorities());

                    SecurityContextHolder.getContext().setAuthentication(auth);
                    System.out.println("DEBUG JwtAuthFilter: SecurityContextHolder updated for: " + username); // Tambahkan ini
                } else {
                    System.out.println("DEBUG JwtAuthFilter: Token is INVALID for username: " + username); // Tambahkan ini
                }
            } else {
                System.out.println("DEBUG JwtAuthFilter: Username is null or already authenticated."); // Tambahkan ini
            }
        } else {
            System.out.println("DEBUG JwtAuthFilter: Authorization header missing or not in 'Bearer ' format."); // Tambahkan ini
        }

        filterChain.doFilter(request, response);
    }
}