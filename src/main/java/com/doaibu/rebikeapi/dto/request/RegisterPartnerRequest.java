package com.doaibu.rebikeapi.dto.request;

import lombok.Getter;

@Getter
public class RegisterPartnerRequest {
    private String firstName;
    private String lastName;
    private String username;
    private String email;
    private String password;
    private String phoneNumber;
    private String locationName;

    private String bankAccountName;
    private String bankAccountNumber;
    private String bankName;
}
