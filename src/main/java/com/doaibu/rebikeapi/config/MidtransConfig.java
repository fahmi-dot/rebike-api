package com.doaibu.rebikeapi.config;

import io.github.cdimascio.dotenv.Dotenv;
import lombok.Data;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
@Data
public class MidtransConfig {
    private String serverKey;
    private String apiUrl;
    private String irisApiKey;
    private String irisApiUrl;

    public MidtransConfig() {
        Dotenv dotenv = Dotenv.load();

        this.serverKey = dotenv.get("MIDTRANS_SERVER_KEY");
        this.apiUrl = dotenv.get("MIDTRANS_API_URL");
        this.irisApiKey = dotenv.get("MIDTRANS_IRIS_API_KEY");
        this.irisApiUrl = dotenv.get("MIDTRANS_IRIS_API_URL");
    }

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}