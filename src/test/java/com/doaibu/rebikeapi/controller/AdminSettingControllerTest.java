package com.doaibu.rebikeapi.controller;

import com.doaibu.rebikeapi.dto.response.other.CommonResponse;
import com.doaibu.rebikeapi.entity.Role;
import com.doaibu.rebikeapi.entity.SystemConfiguration;
import com.doaibu.rebikeapi.entity.User;
import com.doaibu.rebikeapi.repository.RoleRepository;
import com.doaibu.rebikeapi.repository.SystemConfigurationRepository;
import com.doaibu.rebikeapi.repository.UserRepository;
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

import java.math.BigDecimal;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class AdminSettingControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private SystemConfigurationRepository systemConfigurationRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private RoleRepository roleRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JwtUtil jwtUtil;

    private String adminToken;
    private static final String FEE_KEY = "platform_fee_percentage";

    @BeforeEach
    void setUp() {
        systemConfigurationRepository.deleteAll();
        userRepository.deleteAll();
        roleRepository.deleteAll();

        // Create Admin User
        Role adminRoleEntity = roleRepository.save(Role.builder().name(com.doaibu.rebikeapi.constant.UserRole.ADMIN).build());
        User adminUser = User.builder()
                .firstName("Admin")
                .email("admintest@rebike.com")
                .username("admintest")
                .password(passwordEncoder.encode("password"))
                .roles(Set.of(adminRoleEntity))
                .isEnabled(true)
                .isEmailVerified(true)
                .build();
        userRepository.save(adminUser);
        adminToken = jwtUtil.generateToken(adminUser);

        // Set initial fee
        systemConfigurationRepository.save(new SystemConfiguration(FEE_KEY, "0.10"));
    }

    @Test
    void testGetFee() throws Exception {
        mockMvc.perform(get("/api/admin/settings/fee")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andDo(result -> {
                    CommonResponse<Map<String, BigDecimal>> response = objectMapper.readValue(
                            result.getResponse().getContentAsString(), new TypeReference<>() {}
                    );
                    assertEquals("Fee fetched successfully", response.getMessage());
                    assertEquals(0, new BigDecimal("10.0").compareTo(response.getData().get("percentage")));
                });
    }

    @Test
    void testUpdateFee() throws Exception {
        Map<String, String> payload = Map.of("percentage", "15.0");

        mockMvc.perform(post("/api/admin/settings/fee")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isOk())
                .andDo(result -> {
                    CommonResponse<Object> response = objectMapper.readValue(
                            result.getResponse().getContentAsString(), new TypeReference<>() {}
                    );
                    assertEquals("Fee updated successfully", response.getMessage());
                });

        // Verify in DB
        SystemConfiguration updatedConfig = systemConfigurationRepository.findById(FEE_KEY).orElseThrow();
        assertEquals("0.150", new BigDecimal(updatedConfig.getConfigValue()).toPlainString());
    }
}