package com.doaibu.rebikeapi.dto.response;

import com.doaibu.rebikeapi.constant.UserRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LoginResponse {
    private Set<UserRole> roles;
    private String token;
}
