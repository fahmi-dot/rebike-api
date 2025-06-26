package com.doaibu.rebikeapi.dto.response;

import com.doaibu.rebikeapi.entity.Role;
import lombok.Builder;
import lombok.Data;

import java.util.Set;

@Data
@Builder
public class LoginLessorResponse {
    private UserInfo userInfo ;
    private String token;

    @Data
    @Builder
    public static class UserInfo {
        private String userId;
        private String name;
        private String username;
        private String email;
        private Set<Role> role;
        private LessorInfo lessorInfo;

        @Data
        @Builder
        public static class LessorInfo {
            private String bankName;
            private String bankAccountName;
            private String bankAccountNumber;
        }
    }
}
