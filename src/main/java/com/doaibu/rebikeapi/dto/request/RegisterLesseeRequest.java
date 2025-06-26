package com.doaibu.rebikeapi.dto.request;

import lombok.*;

@Data
@Builder
public class RegisterLesseeRequest {
    private String name;
    private String username;
    private String email;
    private String password;
    private String phoneNumber;
}
