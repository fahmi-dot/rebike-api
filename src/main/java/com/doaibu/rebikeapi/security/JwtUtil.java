// be-rebike/src/main/java/com/doaibu/rebikeapi/security/JwtUtil.java
package com.doaibu.rebikeapi.security;

import com.doaibu.rebikeapi.config.JwtConfig;
import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.doaibu.rebikeapi.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JwtUtil {

    private final JwtConfig jwtConfig;

    public String generateToken(User user) {
        // ... (kode generateToken tidak berubah, tapi pastikan ini menghasilkan token dengan benar saat login)
        return JWT.create()
                .withSubject(user.getUsername())
                .withClaim("roles", user.getAuthorities().stream().map(GrantedAuthority::getAuthority).collect(Collectors.toList()))
                .withClaim("firstName", user.getFirstName())
                .withClaim("lastName", user.getLastName())
                .withClaim("email", user.getEmail())
                .withClaim("phoneNumber", user.getPhoneNumber())
                .withClaim("photoUrl", user.getPhotoUrl())
                .withIssuedAt(new Date())
                .withExpiresAt(new Date(System.currentTimeMillis() + jwtConfig.getExpirationMs()))
                .sign(Algorithm.HMAC256(jwtConfig.getSecretKey()));
    }

    public boolean validateToken(String token) {
        try {
            JWTVerifier verifier = JWT.require(Algorithm.HMAC256(jwtConfig.getSecretKey())).build();
            verifier.verify(token);
            System.out.println("DEBUG JwtUtil: Token verification SUCCESS."); // Tambahkan ini
            return true;
        } catch (JWTVerificationException e) {
            System.err.println("DEBUG JwtUtil: Token verification FAILED: " + e.getMessage()); // Tambahkan ini
            return false;
        }
    }

    public String extractUsername(String token) {
        DecodedJWT jwt = JWT.decode(token);
        return jwt.getSubject();
    }
}