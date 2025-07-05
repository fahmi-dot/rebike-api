// be-rebike/src/main/java/com/doaibu/rebikeapi/config/JwtConfig.java
package com.doaibu.rebikeapi.config;

import io.github.cdimascio.dotenv.Dotenv;
import lombok.Data;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
public class JwtConfig {
    private String secretKey;
    private long expirationMs;

    public JwtConfig() {
        Dotenv dotenv = Dotenv.load();

        this.secretKey = dotenv.get("JWT_SECRET_KEY");
        this.expirationMs = Long.parseLong(dotenv.get("JWT_EXPIRATION_MS"));

        // --- TAMBAHKAN BARIS INI ---
        System.out.println("DEBUG JWT Config: Secret Key loaded (first 15 chars): " + (secretKey != null ? secretKey.substring(0, Math.min(secretKey.length(), 15)) + "..." : "null"));
        System.out.println("DEBUG JWT Config: Expiration Ms loaded: " + expirationMs);
        // --- AKHIR TAMBAHAN ---
    }
}