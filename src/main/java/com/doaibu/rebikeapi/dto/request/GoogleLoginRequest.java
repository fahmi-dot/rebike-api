package com.doaibu.rebikeapi.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class GoogleLoginRequest {
    @NotBlank(message = "Google ID Token tidak boleh kosong")
    private String token;
}