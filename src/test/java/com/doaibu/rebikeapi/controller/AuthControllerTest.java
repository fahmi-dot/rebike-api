package com.doaibu.rebikeapi.controller;

import com.doaibu.rebikeapi.constant.Endpoint;
import com.doaibu.rebikeapi.dto.request.LoginRequest;
import com.doaibu.rebikeapi.dto.request.RegisterCustomerRequest;
import com.doaibu.rebikeapi.dto.response.LoginResponse;
import com.doaibu.rebikeapi.dto.response.other.CommonResponse;
import com.doaibu.rebikeapi.entity.Role;
import com.doaibu.rebikeapi.entity.User;
import com.doaibu.rebikeapi.repository.PartnerRepository;
import com.doaibu.rebikeapi.repository.RoleRepository;
import com.doaibu.rebikeapi.repository.UserRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class AuthControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UserRepository userRepository;
    @Autowired private PartnerRepository partnerRepository;
    @Autowired private RoleRepository roleRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        partnerRepository.deleteAll();
        userRepository.deleteAll();
        roleRepository.deleteAll();
    }

    @Test
    void testRegisterCustomerSuccess() throws Exception {
        roleRepository.save(Role.builder().name(com.doaibu.rebikeapi.constant.UserRole.CUSTOMER).build());
        RegisterCustomerRequest request = new RegisterCustomerRequest(
                "Test", "User", "testcust", "customer@rebike.com", "password123", "08123456789"
        );

        mockMvc.perform(post(Endpoint.AUTH + "/register/customer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andDo(result -> {
                    // Verifying the response body is now less important than verifying the DB state
                    Optional<User> createdUserOpt = userRepository.findByEmail("customer@rebike.com");
                    assertTrue(createdUserOpt.isPresent());
                    User createdUser = createdUserOpt.get();
                    assertEquals("Test", createdUser.getFirstName());
                    assertFalse(createdUser.isEmailVerified(), "User should not be verified yet");
                });
    }

    @Test
    void testRegisterCustomer_EmailAlreadyExists() throws Exception {
        roleRepository.save(Role.builder().name(com.doaibu.rebikeapi.constant.UserRole.CUSTOMER).build());
        // Pre-populate user
        User existingUser = User.builder()
                .email("customer@rebike.com").username("existinguser").password("").firstName("").phoneNumber("").isEmailVerified(true)
                .build();
        userRepository.save(existingUser);

        RegisterCustomerRequest request = new RegisterCustomerRequest(
                "Another", "User", "anotheruser", "customer@rebike.com", "password123", "08987654321"
        );

        mockMvc.perform(post(Endpoint.AUTH + "/register/customer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    @Test
    void testLogin_Success() throws Exception {
        Role customerRole = roleRepository.save(Role.builder().name(com.doaibu.rebikeapi.constant.UserRole.CUSTOMER).build());
        User user = User.builder()
                .email("loginuser@rebike.com")
                .username("loginuser")
                .password(passwordEncoder.encode("password123"))
                .firstName("Login")
                .phoneNumber("123")
                .isEmailVerified(true) // Must be verified to login
                .isEnabled(true)
                .roles(Set.of(customerRole))
                .build();
        userRepository.save(user);

        LoginRequest loginRequest = new LoginRequest("loginuser@rebike.com", "password123");

        mockMvc.perform(post(Endpoint.AUTH + "/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andDo(result -> {
                    CommonResponse<LoginResponse> response = objectMapper.readValue(
                            result.getResponse().getContentAsString(), new TypeReference<>() {}
                    );
                    assertEquals("Login successfully.", response.getMessage());
                    assertNotNull(response.getData().getToken());
                    assertTrue(response.getData().getRoles().contains(com.doaibu.rebikeapi.constant.UserRole.CUSTOMER));
                });
    }

    @Test
    void testLogin_WrongPassword() throws Exception {
        Role customerRole = roleRepository.save(Role.builder().name(com.doaibu.rebikeapi.constant.UserRole.CUSTOMER).build());
        User user = User.builder()
                .email("loginuser@rebike.com")
                .username("loginuser")
                .password(passwordEncoder.encode("password123"))
                .firstName("Login")
                .phoneNumber("123")
                .isEmailVerified(true)
                .isEnabled(true)
                .roles(Set.of(customerRole))
                .build();
        userRepository.save(user);

        LoginRequest loginRequest = new LoginRequest("loginuser@rebike.com", "wrongpassword");

        mockMvc.perform(post(Endpoint.AUTH + "/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized()); // Expect 401 Unauthorized
    }
}