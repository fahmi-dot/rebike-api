package com.doaibu.rebikeapi.controller;

import com.doaibu.rebikeapi.dto.response.BikeResponse;
import com.doaibu.rebikeapi.dto.response.other.CommonResponse;
import com.doaibu.rebikeapi.dto.response.other.PagedResponse;
import com.doaibu.rebikeapi.entity.*;
import com.doaibu.rebikeapi.repository.*;
import com.doaibu.rebikeapi.util.GeometryUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class PublicControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private BikeRepository bikeRepository;
    @Autowired private PickupPointRepository pickupPointRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private PartnerRepository partnerRepository;
    @Autowired private RoleRepository roleRepository;
    @Autowired private PasswordEncoder passwordEncoder; // Added for password encoding

    @BeforeEach
    void setUp() {
        bikeRepository.deleteAll();
        pickupPointRepository.deleteAll();
        partnerRepository.deleteAll();
        userRepository.deleteAll();
        roleRepository.deleteAll();

        // Create a partner to own the bike
        Role partnerRole = roleRepository.save(Role.builder().name(com.doaibu.rebikeapi.constant.UserRole.PARTNER).build());

        // FIX: Added missing non-null fields (phoneNumber, password)
        User partnerUser = User.builder()
                .email("publicpartner@rebike.com")
                .username("publicpartner")
                .password(passwordEncoder.encode("password")) // Always encode password
                .phoneNumber("081234567890") // Added phone number
                .firstName("Public")
                .roles(Set.of(partnerRole))
                .build();

        Partner partner = Partner.builder().user(partnerUser).location(GeometryUtil.createPoint(-7.98, 112.63)).build();
        partnerUser.setPartnerDetail(partner);
        userRepository.save(partnerUser);

        // Create a bike
        Bike bike = Bike.builder()
                .name("Public Bike")
                .partner(partnerUser)
                .status(com.doaibu.rebikeapi.constant.BikeStatus.AVAILABLE) // Must be available
                .plateNumber("N 9999 PUB").brand("Public").year(2022).machineCapacity("1cc").transmissionType("")
                .photoURL("").weekdayPricePerDay(BigDecimal.TEN).weekendPricePerDay(BigDecimal.TEN)
                .build();
        bikeRepository.save(bike);
    }

    @Test
    void testFindNearbyBikes() throws Exception {
        mockMvc.perform(get("/api/public/bikes/nearby")
                        .param("lat", "-7.981") // Close to the bike's location
                        .param("lon", "112.631"))
                .andExpect(status().isOk())
                .andDo(result -> {
                    CommonResponse<PagedResponse<BikeResponse>> response = objectMapper.readValue(
                            result.getResponse().getContentAsString(), new TypeReference<>() {}
                    );
                    assertEquals("Nearby bikes retrieved successfully.", response.getMessage());
                    assertEquals(1, response.getData().getTotalElements());
                    assertEquals("Public Bike", response.getData().getData().get(0).getName());
                });
    }

    @Test
    void testFindNearbyBikes_NoResults() throws Exception {
        mockMvc.perform(get("/api/public/bikes/nearby")
                        .param("lat", "0.0") // Far from the bike's location
                        .param("lon", "0.0"))
                .andExpect(status().isOk())
                .andDo(result -> {
                    CommonResponse<PagedResponse<BikeResponse>> response = objectMapper.readValue(
                            result.getResponse().getContentAsString(), new TypeReference<>() {}
                    );
                    assertEquals(0, response.getData().getTotalElements());
                });
    }
}