package com.doaibu.rebikeapi.dto.request;

import lombok.Getter;

@Getter
public class RegisterCustomerRequest {
    private String firstName;
    private String lastName;
    private String username;
    private String email;
    private String password;
    private String phoneNumber;
}
