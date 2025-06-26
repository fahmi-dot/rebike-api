package com.doaibu.rebikeapi.service;

import com.doaibu.rebikeapi.constant.UserRole;
import com.doaibu.rebikeapi.dto.request.LoginRequest;
import com.doaibu.rebikeapi.dto.request.RegisterLesseeRequest;
import com.doaibu.rebikeapi.dto.request.RegisterLessorRequest;
import com.doaibu.rebikeapi.dto.response.LoginLesseeResponse;
import com.doaibu.rebikeapi.dto.response.LoginLessorResponse;
import com.doaibu.rebikeapi.entity.Lessor;
import com.doaibu.rebikeapi.entity.Role;
import com.doaibu.rebikeapi.entity.User;
import com.doaibu.rebikeapi.repository.UserRepository;
import com.doaibu.rebikeapi.security.JwtUtil;
import com.doaibu.rebikeapi.util.TokenHolder;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final RoleService roleService;
    private final PasswordEncoder passwordEncoder;

    private final JwtUtil jwtUtil;
    private final TokenHolder tokenHolder;

    @Transactional
    public String registerLessee(RegisterLesseeRequest registerLesseeRequest) {
        String result = existChecker(registerLesseeRequest.getUsername(), registerLesseeRequest.getEmail());

        if (result.equals("Pass")) {
            Set<Role> roles = new HashSet<>();
            roles.add(roleService.getOrCreate(UserRole.LESSEE));

            User user = mapToLessee(registerLesseeRequest, roles);
            userRepository.save(user);

            return "Success";
        }
        return result;

    }

    @Transactional
    public String registerLessor(RegisterLessorRequest registerLessorRequest) {
        String result = existChecker(registerLessorRequest.getUsername(), registerLessorRequest.getEmail());

        if (result.equals("Pass")) {
            Set<Role> roles = new HashSet<>();
            roles.add(roleService.getOrCreate(UserRole.LESSOR));

            User user = mapToLessor(registerLessorRequest, roles);
            userRepository.save(user);

            return "Success";
        }
        return result;

    }

    public LoginLesseeResponse login(LoginRequest loginRequest) {
        User user = userRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new RuntimeException("Username or password is incorrect"));

        if (passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            String token = jwtUtil.generateToken(user.getUsername());
            return mapToLoginLesseeResponse(user, token);
        }
        return null;
    }

    public User mapToLessee(RegisterLesseeRequest registerLesseeRequest, Set<Role> roles) {
        return User.builder()
                .name(registerLesseeRequest.getName())
                .username(registerLesseeRequest.getUsername())
                .email(registerLesseeRequest.getEmail())
                .password(passwordEncoder.encode(registerLesseeRequest.getPassword()))
                .phoneNumber(registerLesseeRequest.getPhoneNumber())
                .roles(roles)
                .createdAt(LocalDateTime.now())
                .isAccountNonExpired(true)
                .isAccountNonLocked(true)
                .isCredentialsNonExpired(true)
                .isEnabled(true)
                .build();
    }

    public User mapToLessor(RegisterLessorRequest registerLessorRequest, Set<Role> roles) {
        User user = User.builder()
                .name(registerLessorRequest.getName())
                .username(registerLessorRequest.getUsername())
                .email(registerLessorRequest.getEmail())
                .password(passwordEncoder.encode(registerLessorRequest.getPassword()))
                .phoneNumber(registerLessorRequest.getPhoneNumber())
                .roles(roles)
                .createdAt(LocalDateTime.now())
                .isAccountNonExpired(true)
                .isAccountNonLocked(true)
                .isCredentialsNonExpired(true)
                .isEnabled(true)
                .build();

        Lessor lessor = Lessor.builder()
                .user(user)
                .bankAccountName(registerLessorRequest.getBankAccountName())
                .bankAccountNumber(registerLessorRequest.getBankAccountNumber())
                .bankName(registerLessorRequest.getBankName())
                .build();

        user.setLessorInfo(lessor);

        return user;
    }

    public LoginLesseeResponse mapToLoginLesseeResponse(User user, String token) {
        return LoginLesseeResponse.builder()
                .userInfo(LoginLesseeResponse.UserInfo.builder()
                        .userId(user.getId())
                        .name(user.getName())
                        .username(user.getUsername())
                        .email(user.getEmail())
                        .role(user.getRoles())
                        .build()
                )
                .token(token)
                .build();
    }

    public LoginLessorResponse mapToLoginLessorResponse(User user, String token) {
        return LoginLessorResponse.builder()
                .userInfo(LoginLessorResponse.UserInfo.builder()
                        .userId(user.getId())
                        .name(user.getName())
                        .username(user.getUsername())
                        .email(user.getEmail())
                        .role(user.getRoles())
                        .lessorInfo(LoginLessorResponse.UserInfo.LessorInfo.builder()
                                .bankName(user.getLessorInfo().getBankName())
                                .bankAccountName(user.getLessorInfo().getBankAccountName())
                                .bankAccountNumber(user.getLessorInfo().getBankAccountNumber())
                                .build()
                        )
                        .build()
                )
                .token(token)
                .build();
    }

    public String existChecker(String username, String email) {
        if (userRepository.existsByUsername(username)) {
            return "Username already exists";
        }
        if (userRepository.existsByEmail(email)) {
            return "Email already exists";
        }
        return "Pass";
    }
}
