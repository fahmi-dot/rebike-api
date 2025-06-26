package com.doaibu.rebikeapi.dto.request;

import lombok.*;

@Data
@Builder
public class LoginRequest {
    private String email;
    private String password;
}
