package com.doaibu.rebikeapi.controller;

import com.doaibu.rebikeapi.dto.request.SuspendUserRequest;
import com.doaibu.rebikeapi.dto.request.UsagePolicyRequest;
import com.doaibu.rebikeapi.dto.response.UsagePolicyResponse;
import com.doaibu.rebikeapi.dto.response.UserResponse;
import com.doaibu.rebikeapi.dto.response.other.CommonResponse;
import com.doaibu.rebikeapi.entity.Partner;
import com.doaibu.rebikeapi.entity.Role;
import com.doaibu.rebikeapi.entity.User;
import com.doaibu.rebikeapi.entity.UsagePolicy;
import com.doaibu.rebikeapi.repository.PartnerRepository;
import com.doaibu.rebikeapi.repository.RoleRepository;
import com.doaibu.rebikeapi.repository.UserRepository;
import com.doaibu.rebikeapi.repository.UsagePolicyRepository;
import com.doaibu.rebikeapi.security.JwtUtil;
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

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class AdminControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UserRepository userRepository;
    @Autowired private RoleRepository roleRepository;
    @Autowired private UsagePolicyRepository usagePolicyRepository;
    @Autowired private PartnerRepository partnerRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JwtUtil jwtUtil;

    private String adminToken;
    private User regularUser;

    @BeforeEach
    void setUp() {
        usagePolicyRepository.deleteAll();
        partnerRepository.deleteAll();
        userRepository.deleteAll();
        roleRepository.deleteAll();

        // Create Roles
        Role adminRoleEntity = roleRepository.save(Role.builder().name(com.doaibu.rebikeapi.constant.UserRole.ADMIN).build());
        Role userRoleEntity = roleRepository.save(Role.builder().name(com.doaibu.rebikeapi.constant.UserRole.CUSTOMER).build());

        // Create Admin User for Authentication
        User adminUser = User.builder()
                .firstName("Admin")
                .email("admintest@rebike.com")
                .username("admintest")
                .password(passwordEncoder.encode("password"))
                .roles(Set.of(adminRoleEntity))
                .isEmailVerified(true)
                .isEnabled(true)
                .build();
        userRepository.save(adminUser);
        adminToken = jwtUtil.generateToken(adminUser);

        // Create a Regular User for manipulation
        regularUser = User.builder()
                .firstName("Regular")
                .lastName("User")
                .email("regulartest@rebike.com")
                .username("regulartest")
                .password(passwordEncoder.encode("password"))
                .roles(Set.of(userRoleEntity))
                .isEnabled(true)
                .isEmailVerified(true)
                .isAccountNonLocked(true)
                .build();
        userRepository.save(regularUser);
    }

    @Test
    void testCreateUsagePolicySuccess() throws Exception {
        UsagePolicyRequest request = new UsagePolicyRequest("New Policy Title");

        mockMvc.perform(post("/api/admin/usage-policies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isCreated())
                .andDo(result -> {
                    CommonResponse<UsagePolicyResponse> response = objectMapper.readValue(
                            result.getResponse().getContentAsString(), new TypeReference<>() {}
                    );

                    assertEquals("Usage policy created successfully.", response.getMessage());
                    assertNotNull(response.getData());
                    assertEquals("New Policy Title", response.getData().getPolicyName());
                    assertTrue(usagePolicyRepository.existsById(response.getData().getId()));
                });
    }

    @Test
    void testGetAllUsagePoliciesSuccess() throws Exception {
        usagePolicyRepository.save(UsagePolicy.builder().policyName("Policy 1").build());
        usagePolicyRepository.save(UsagePolicy.builder().policyName("Policy 2").build());

        mockMvc.perform(get("/api/admin/usage-policies")
                        .accept(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andDo(result -> {
                    CommonResponse<List<UsagePolicyResponse>> response = objectMapper.readValue(
                            result.getResponse().getContentAsString(), new TypeReference<>() {}
                    );
                    assertEquals("All usage policies retrieved successfully.", response.getMessage());
                    assertEquals(2, response.getData().size());
                });
    }

    @Test
    void testDeleteUsagePolicySuccess() throws Exception {
        UsagePolicy policy = usagePolicyRepository.save(UsagePolicy.builder().policyName("To Be Deleted").build());
        String policyId = policy.getId();
        assertTrue(usagePolicyRepository.existsById(policyId));

        mockMvc.perform(delete("/api/admin/usage-policies/" + policyId)
                        .accept(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andDo(result -> {
                    CommonResponse<String> response = objectMapper.readValue(
                            result.getResponse().getContentAsString(), new TypeReference<>() {}
                    );
                    assertEquals("Usage policy deleted successfully.", response.getMessage());
                    assertFalse(usagePolicyRepository.existsById(policyId));
                });
    }

    @Test
    void testGetUserByIdSuccess() throws Exception {
        mockMvc.perform(get("/api/admin/users/" + regularUser.getId())
                        .accept(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andDo(result -> {
                    CommonResponse<UserResponse> response = objectMapper.readValue(
                            result.getResponse().getContentAsString(), new TypeReference<>() {}
                    );
                    assertEquals("User details retrieved successfully.", response.getMessage());
                    assertNotNull(response.getData());
                    assertEquals("Regular", response.getData().getFirstName());
                    assertEquals("regulartest", response.getData().getUsername());
                });
    }

    @Test
    void testUpdateUserStatusSuccess() throws Exception {
        assertTrue(regularUser.isEnabled());
        Map<String, Boolean> request = Map.of("isEnabled", false);

        mockMvc.perform(patch("/api/admin/users/" + regularUser.getId() + "/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());

        User updatedUser = userRepository.findById(regularUser.getId()).orElseThrow();
        assertFalse(updatedUser.isEnabled());
    }

    @Test
    void testSuspendUserSuccess() throws Exception {
        assertTrue(regularUser.isAccountNonLocked());
        SuspendUserRequest request = new SuspendUserRequest("Violation of terms.");

        mockMvc.perform(patch("/api/admin/users/" + regularUser.getId() + "/suspend")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());

        User suspendedUser = userRepository.findById(regularUser.getId()).orElseThrow();
        assertFalse(suspendedUser.isAccountNonLocked());
        assertEquals("Violation of terms.", suspendedUser.getSuspendReason());
    }

    @Test
    void testVerifyPartnerNotFound() throws Exception {
        Map<String, Boolean> request = Map.of("isVerified", true);

        mockMvc.perform(patch("/api/admin/partners/non-existent-id/verify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNotFound())
                .andDo(result -> {
                    CommonResponse<String> response = objectMapper.readValue(
                            result.getResponse().getContentAsString(), new TypeReference<>() {}
                    );
                    assertEquals("Partner not found.", response.getMessage());
                });
    }
}