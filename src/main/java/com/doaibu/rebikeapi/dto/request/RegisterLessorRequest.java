package com.doaibu.rebikeapi.dto.request;

import lombok.*;

@Data
@Builder
public class RegisterLessorRequest {
    private String name;
    private String username;
    private String email;
    private String password;
    private String phoneNumber;
    private String bankAccountName;
    private String bankAccountNumber;
    private String bankName;
}
