package com.doaibu.rebikeapi.controller;

import com.doaibu.rebikeapi.service.AdminSettingService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Map;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdminSettingController.class)
public class AdminSettingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AdminSettingService adminSettingService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testGetFee() throws Exception {
        // Given
        when(adminSettingService.getPlatformFeePercentage()).thenReturn(new BigDecimal("0.10"));

        // When & Then
        mockMvc.perform(get("/api/admin/settings/fee")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.message").value("Fee fetched successfully"))
                .andExpect(jsonPath("$.data.percentage").value(10.0));
    }

    @Test
    void testUpdateFee() throws Exception {
        // Given
        Map<String, String> payload = Map.of("percentage", "15.0");

        // When & Then
        mockMvc.perform(post("/api/admin/settings/fee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.message").value("Fee updated successfully"));
    }
}
