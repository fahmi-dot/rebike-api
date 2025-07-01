package com.doaibu.rebikeapi.dto.response;

import com.doaibu.rebikeapi.constant.UserRole;
import lombok.Builder;
import lombok.Data;

import java.util.Set;

@Data
@Builder
public class LoginResponse {
    private Set<UserRole> roles;
    private String token;
}
