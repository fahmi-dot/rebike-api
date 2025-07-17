package com.doaibu.rebikeapi.controller;

import com.doaibu.rebikeapi.constant.UserRole;
import com.doaibu.rebikeapi.dto.request.PartnerUpdateRequest;
import com.doaibu.rebikeapi.dto.response.BikeResponse;
import com.doaibu.rebikeapi.dto.response.other.CommonResponse;
import com.doaibu.rebikeapi.dto.response.other.PagedResponse;
import com.doaibu.rebikeapi.entity.Bike;
import com.doaibu.rebikeapi.entity.Partner;
import com.doaibu.rebikeapi.entity.Role;
import com.doaibu.rebikeapi.entity.User;
import com.doaibu.rebikeapi.repository.BikeRepository;
import com.doaibu.rebikeapi.repository.PartnerRepository;
import com.doaibu.rebikeapi.repository.RoleRepository;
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
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class PartnerControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UserRepository userRepository;
    @Autowired private RoleRepository roleRepository;
    @Autowired private PartnerRepository partnerRepository;
    @Autowired private BikeRepository bikeRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JwtUtil jwtUtil;

    private String partnerToken;
    private User partnerUser;

    @BeforeEach
    void setUp() {
        bikeRepository.deleteAll();
        partnerRepository.deleteAll();
        userRepository.deleteAll();
        roleRepository.deleteAll();

        Role partnerRole = roleRepository.save(Role.builder().name(UserRole.PARTNER).build());

        partnerUser = User.builder()
                .firstName("Partner")
                .email("partner@rebike.com")
                .username("partner")
                .password(passwordEncoder.encode("password"))
                .roles(java.util.Set.of(partnerRole))
                .isEmailVerified(true)
                .isEnabled(true)
                .build();
        Partner partner = Partner.builder()
                .user(partnerUser)
                .isVerified(true) // Verified for testing
                .isActive(true)
                .bankName("BCA")
                .bankAccountNumber("1234567890")
                .bankAccountName("Partner Test")
                .build();
        partnerUser.setPartnerDetail(partner);
        userRepository.save(partnerUser);

        partnerToken = jwtUtil.generateToken(partnerUser);
    }

    @Test
    void testAddBikeSuccess() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "test-bike.jpg", "image/jpeg", "test image".getBytes());

        mockMvc.perform(multipart("/api/partner/bikes")
                        .file(file)
                        .header("Authorization", "Bearer " + partnerToken)
                        .param("name", "New Honda Beat")
                        .param("plateNumber", "N 5555 XYZ")
                        .param("brand", "Honda")
                        .param("year", "2023")
                        .param("machineCapacity", "110cc")
                        .param("transmissionType", "AUTOMATIC")
                        .param("weekdayPricePerDay", "50000")
                        .param("weekendPricePerDay", "60000"))
                .andExpect(status().isCreated())
                .andDo(result -> {
                    CommonResponse<BikeResponse> response = objectMapper.readValue(
                            result.getResponse().getContentAsString(), new TypeReference<>() {}
                    );
                    assertEquals("Bike added successfully", response.getMessage());
                    Optional<Bike> createdBike = bikeRepository.findByPlateNumber("N 5555 XYZ");
                    assertTrue(createdBike.isPresent());
                    assertEquals("New Honda Beat", createdBike.get().getName());
                });
    }

    @Test
    void testGetAllMyBikes() throws Exception {
        Bike bike = Bike.builder()
                .name("Test Bike")
                .partner(partnerUser)
                .status(com.doaibu.rebikeapi.constant.BikeStatus.AVAILABLE)
                .plateNumber("N 4321 TST")
                .brand("Test").year(2022).machineCapacity("1cc").transmissionType("").photoURL("")
                .weekdayPricePerDay(BigDecimal.ONE).weekendPricePerDay(BigDecimal.ONE)
                .build();
        bikeRepository.save(bike);

        mockMvc.perform(get("/api/partner/bikes")
                        .header("Authorization", "Bearer " + partnerToken))
                .andExpect(status().isOk())
                .andDo(result -> {
                    CommonResponse<PagedResponse<BikeResponse>> response = objectMapper.readValue(
                            result.getResponse().getContentAsString(), new TypeReference<>() {}
                    );
                    assertEquals("All my bikes retrieved successfully", response.getMessage());
                    assertEquals(1, response.getData().getTotalElements());
                    assertEquals("Test Bike", response.getData().getData().get(0).getName());
                });
    }

    @Test
    void testUpdateBankInformationSuccess() throws Exception {
        PartnerUpdateRequest request = new PartnerUpdateRequest("Mandiri", "Partner Test Updated", "0987654321");

        mockMvc.perform(put("/api/partner/bank-info")
                        .header("Authorization", "Bearer " + partnerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        Partner updatedPartner = partnerRepository.findById(partnerUser.getPartnerDetail().getId()).orElseThrow();
        assertEquals("Mandiri", updatedPartner.getBankName());
        assertEquals("0987654321", updatedPartner.getBankAccountNumber());
    }
}