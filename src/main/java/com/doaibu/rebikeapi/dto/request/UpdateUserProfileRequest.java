package com.doaibu.rebikeapi.dto.request;

import lombok.Data;

@Data
public class UpdateUserProfileRequest {
    private String firstName;
    private String lastName;
    private String username;
    private String phoneNumber;
}
