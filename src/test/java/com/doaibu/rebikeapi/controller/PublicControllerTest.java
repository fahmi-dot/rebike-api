package com.doaibu.rebikeapi.controller;

import com.doaibu.rebikeapi.dto.response.BikeDetailResponse;
import com.doaibu.rebikeapi.dto.response.BikeResponse;
import com.doaibu.rebikeapi.dto.response.PickupPointResponse;
import com.doaibu.rebikeapi.dto.response.other.PagedResponse;
import com.doaibu.rebikeapi.service.BikeService;
import com.doaibu.rebikeapi.service.MidtransService;
import com.doaibu.rebikeapi.service.PickupPointService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PublicController.class)
public class PublicControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean private PickupPointService pickupPointService;
    @MockBean private BikeService bikeService;
    @MockBean private MidtransService midtransService;

    @Test
    void testFindNearbyBikes() throws Exception {
        PagedResponse<BikeResponse> pagedResponse = new PagedResponse<>(Collections.singletonList(new BikeResponse()), 1, 1, 0, 1);
        when(bikeService.findNearbyBikes(anyDouble(), anyDouble(), anyDouble(), any(Pageable.class))).thenReturn(pagedResponse);

        mockMvc.perform(get("/api/public/bikes/nearby")
                        .param("lat", "1.0")
                        .param("lon", "1.0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Nearby bikes retrieved successfully."));
    }

    @Test
    void testGetAllPickupPoints() throws Exception {
        when(pickupPointService.getAllPickupPoints()).thenReturn(Collections.singletonList(new PickupPointResponse()));

        mockMvc.perform(get("/api/public/pickup-points"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("All pickup points retrieved successfully"));
    }

    @Test
    void testGetAllBikes() throws Exception {
        PagedResponse<BikeResponse> pagedResponse = new PagedResponse<>(Collections.singletonList(new BikeResponse()), 1, 1, 0, 1);
        when(bikeService.getAllBikes(any(Pageable.class), any(), any(), any())).thenReturn(pagedResponse);

        mockMvc.perform(get("/api/public/bikes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("All bikes retrieved successfully"));
    }

    @Test
    void testGetAllAvailableBikes() throws Exception {
        PagedResponse<BikeResponse> pagedResponse = new PagedResponse<>(Collections.singletonList(new BikeResponse()), 1, 1, 0, 1);
        when(bikeService.getAllAvailableBikes(any(Pageable.class))).thenReturn(pagedResponse);

        mockMvc.perform(get("/api/public/available-bikes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("All bikes retrieved successfully"));
    }

    @Test
    void testGetBikeById() throws Exception {
        when(bikeService.getBikeById(anyString())).thenReturn(new BikeDetailResponse());

        mockMvc.perform(get("/api/public/bike/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Bike retrieved successfully"));
    }

    @Test
    void testHandleWebhook() throws Exception {
        doNothing().when(midtransService).handleWebhook(any());

        mockMvc.perform(post("/api/public/notification")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("status_code", "200"))))
                .andExpect(status().isOk());
    }
}