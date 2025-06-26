package com.doaibu.rebikeapi.util;

import com.doaibu.rebikeapi.security.JwtUtil;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TokenHolder {
    private final HttpServletRequest request;
    private final JwtUtil jwtUtil;

    public String getUsername() {
        String token = request.getHeader("Authorization").substring(7);

        return jwtUtil.extractUsername(token);
    }
}