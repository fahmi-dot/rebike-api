package com.doaibu.rebikeapi.dto.response;

import com.doaibu.rebikeapi.entity.Role;
import lombok.*;

import java.util.Set;

@Data
@Builder
public class LoginLesseeResponse {
    private UserInfo userInfo;
    private String token;

    @Data
    @Builder
    public static class UserInfo {
        private String userId;
        private String name;
        private String username;
        private String email;
        private Set<Role> role;
    }
}
