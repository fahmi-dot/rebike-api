package com.doaibu.rebikeapi.controller;

import com.doaibu.rebikeapi.constant.BookingStatus;
import com.doaibu.rebikeapi.dto.request.ConfirmTransactionRequest;
import com.doaibu.rebikeapi.dto.request.TransactionRequest;
import com.doaibu.rebikeapi.dto.response.BookingResponse;
import com.doaibu.rebikeapi.dto.response.TransactionDetailResponse;
import com.doaibu.rebikeapi.dto.response.TransactionResponse;
import com.doaibu.rebikeapi.dto.response.UserResponse;
import com.doaibu.rebikeapi.dto.response.other.PagedResponse;
import com.doaibu.rebikeapi.entity.User;
import com.doaibu.rebikeapi.service.TransactionService;
import com.doaibu.rebikeapi.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CustomerController.class)
public class CustomerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean private TransactionService transactionService;
    @MockBean private UserService userService;

    @BeforeEach
    void setUp() {
        User user = new User();
        user.setId("test-user-id");
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(user, null));
    }

    @Test
    @WithMockUser
    void testCreateBooking() throws Exception {
        TransactionRequest request = new TransactionRequest();
        when(transactionService.createBooking(any(TransactionRequest.class))).thenReturn(new BookingResponse());

        mockMvc.perform(post("/api/customer/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Booking created successfully"));
    }

    @Test
    @WithMockUser
    void testCancelBooking() throws Exception {
        doNothing().when(transactionService).processFailedOrCancelledPayment(anyString());

        mockMvc.perform(patch("/api/customer/transactions/1/cancel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Booking cancelled successfully"));
    }

    @Test
    @WithMockUser
    void testGetTransactionHistory() throws Exception {
        PagedResponse<TransactionResponse> pagedResponse = new PagedResponse<>(Collections.singletonList(new TransactionResponse()), 1, 1, 0, 1);
        when(transactionService.getTransactionHistory(any(Pageable.class))).thenReturn(pagedResponse);

        mockMvc.perform(get("/api/customer/transactions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Transaction history retrieved successfully"));
    }

    @Test
    @WithMockUser
    void testGetTransactionDetails() throws Exception {
        when(transactionService.getTransactionDetails(anyString())).thenReturn(new TransactionDetailResponse());

        mockMvc.perform(get("/api/customer/transactions/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Transaction details retrieved successfully"));
    }

    @Test
    @WithMockUser
    void testGetMyCustomerProfile() throws Exception {
        when(userService.getCustomerProfile(anyString())).thenReturn(new UserResponse());

        mockMvc.perform(get("/api/customer/profile"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Customer profile retrieved successfully"));
    }

    @Test
    @WithMockUser
    void testUpdateBookingStatus() throws Exception {
        ConfirmTransactionRequest request = new ConfirmTransactionRequest(BookingStatus.COMPLETED);
        doNothing().when(transactionService).updateBookingStatusByPartner(anyString(), any(BookingStatus.class));

        mockMvc.perform(post("/api/customer/transactions/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Transaction status updated successfully"));
    }
}