package com.doaibu.rebikeapi.controller;

import com.doaibu.rebikeapi.constant.BikeStatus;
import com.doaibu.rebikeapi.constant.BookingStatus;
import com.doaibu.rebikeapi.dto.request.*;
import com.doaibu.rebikeapi.dto.response.*;
import com.doaibu.rebikeapi.dto.response.other.PagedResponse;
import com.doaibu.rebikeapi.service.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PartnerController.class)
@WithMockUser
public class PartnerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Mock private BikeService bikeService;
    @Mock private PartnerService partnerService;
    @Mock private TransactionService transactionService;
    @Mock private PayoutService payoutService;
    @Mock private UserService userService;
    @Mock private UsagePolicyService usagePolicyService;
    @Mock private PickupPointService pickupPointService;

    @Test
    void testUpdatePartnerProfile() throws Exception {
        doNothing().when(partnerService).updatePartnerProfile(any(PartnerDetailUpdateRequest.class));
        mockMvc.perform(put("/api/partner/profile")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new PartnerDetailUpdateRequest())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Profile updated successfully"));
    }

    @Test
    void testActiveInactiveProfile() throws Exception {
        doNothing().when(partnerService).activeInactiveProfile();
        mockMvc.perform(patch("/api/partner/active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Update status asctive profile successfully"));
    }

    @Test
    void testAddBike() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "test.jpg", "image/jpeg", "some-image".getBytes());
        when(bikeService.addBike(any(), any(), any(), any(), any(), any(), any(), any(), any())).thenReturn(new BikeResponse());
        mockMvc.perform(multipart("/api/partner/bikes")
                        .file(file)
                        .param("name", "test bike")
                        .param("plateNumber", "B1234CD")
                        .param("brand", "Test Brand")
                        .param("year", "2022")
                        .param("machineCapacity", "155cc")
                        .param("transmissionType", "Automatic")
                        .param("weekdayPricePerDay", "100000")
                        .param("weekendPricePerDay", "120000"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Bike added successfully"));
    }

    @Test
    void testGetAllMyBikes() throws Exception {
        PagedResponse<BikeResponse> pagedResponse = new PagedResponse<>(Collections.singletonList(new BikeResponse()), 1, 1, 0, 1);
        when(bikeService.getAllMyBikes(any(Pageable.class))).thenReturn(pagedResponse);
        mockMvc.perform(get("/api/partner/bikes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("All my bikes retrieved successfully"));
    }

    @Test
    void testGetBikeById() throws Exception {
        when(bikeService.getBikeById(anyString())).thenReturn(new BikeDetailResponse());
        mockMvc.perform(get("/api/partner/bikes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Bike retrieved successfully"));
    }

    @Test
    void testUpdateBike() throws Exception {
        when(bikeService.updateBike(anyString(), any(BikeRequest.class))).thenReturn(new BikeResponse());
        mockMvc.perform(put("/api/partner/bikes/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new BikeRequest())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Bike updated successfully"));
    }

    @Test
    void testUpdateBikeStatus() throws Exception {
        UpdateBikeStatusRequest request = new UpdateBikeStatusRequest(BikeStatus.AVAILABLE);
        when(bikeService.updateBikeStatus(anyString(), any(BikeStatus.class))).thenReturn(new BikeResponse());
        mockMvc.perform(put("/api/partner/bikes/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Bike status updated successfully"));
    }

    @Test
    void testDeleteBike() throws Exception {
        doNothing().when(bikeService).deleteBike(anyString());
        mockMvc.perform(delete("/api/partner/bikes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Bike deleted successfully"));
    }

    @Test
    void testGetBankInformation() throws Exception {
        when(partnerService.getBankInformation()).thenReturn(new PartnerDetailResponse());
        mockMvc.perform(get("/api/partner/bank-info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Bank information retrieved successfully"));
    }

    @Test
    void testUpdateBankInformation() throws Exception {
        doNothing().when(partnerService).updateBankInformation(any(PartnerUpdateRequest.class));
        mockMvc.perform(put("/api/partner/bank-info")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new PartnerUpdateRequest())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Bank information updated successfully"));
    }

    @Test
    void testGetTransactions() throws Exception {
        PagedResponse<TransactionDetailResponse> pagedResponse = new PagedResponse<>(Collections.singletonList(new TransactionDetailResponse()), 1, 1, 0, 1);
        when(transactionService.getTransactionsForPartner(any(Pageable.class), any())).thenReturn(pagedResponse);
        mockMvc.perform(get("/api/partner/transactions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Partner transactions retrieved successfully"));
    }

    @Test
    void testGetTransactionDetails() throws Exception {
        when(transactionService.getTransactionDetails(anyString())).thenReturn(new TransactionDetailResponse());
        mockMvc.perform(get("/api/partner/transactions/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Partner transaction details retrieved successfully"));
    }

    @Test
    void testCancelBooking() throws Exception {
        doNothing().when(transactionService).processFailedOrCancelledPayment(anyString());
        mockMvc.perform(patch("/api/partner/transactions/1/cancel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Booking cancelled successfully"));
    }

    @Test
    void testUpdateBookingStatus() throws Exception {
        ConfirmTransactionRequest request = new ConfirmTransactionRequest(BookingStatus.CONFIRMED);
        doNothing().when(transactionService).updateBookingStatusByPartner(anyString(), any(BookingStatus.class));
        mockMvc.perform(post("/api/partner/transactions/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Transaction status updated successfully"));
    }

    @Test
    void testGetFinancialSummary() throws Exception {
        when(transactionService.getFinancialSummaryForPartner()).thenReturn(new FinancialSummaryResponse());
        mockMvc.perform(get("/api/partner/financial-summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Financial summary retrieved successfully"));
    }

    @Test
    void testGetPayoutHistory() throws Exception {
        when(payoutService.getPayoutsForPartner()).thenReturn(Collections.singletonList(new PayoutResponse()));
        mockMvc.perform(get("/api/partner/payouts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Payout history retrieved"));
    }

    @Test
    void testRequestPayout() throws Exception {
        PayoutRequest request = new PayoutRequest(BigDecimal.TEN);
        when(payoutService.requestPayout(any(PayoutRequest.class))).thenReturn(new PayoutResponse());
        mockMvc.perform(post("/api/partner/payouts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Payout request submitted"));
    }

    @Test
    void testGetRevenueTrend() throws Exception {
        when(transactionService.getRevenueTrendForPartner()).thenReturn(new RevenueTrendResponse());
        mockMvc.perform(get("/api/partner/dashboard/revenue-trend"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Revenue trend retrieved successfully"));
    }

    @Test
    void testGetMyPartnerProfile() throws Exception {
        when(userService.getPartnerProfile()).thenReturn(new PartnerDetailResponse());
        mockMvc.perform(get("/api/partner/profile"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Partner profile retrieved successfully"));
    }

    @Test
    void testCreateUsagePolicy() throws Exception {
        UsagePolicyRequest request = new UsagePolicyRequest("title");
        when(usagePolicyService.createPartnerPolicy(any(UsagePolicyRequest.class))).thenReturn(new UsagePolicyResponse());
        mockMvc.perform(post("/api/partner/usage-policies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Custom usage policy created successfully"));
    }

    @Test
    void testCreatePickupPoint() throws Exception {
        PickupPointRequest request = new PickupPointRequest();
        when(pickupPointService.createPartnerPickupPoint(any(PickupPointRequest.class))).thenReturn(new PickupPointResponse());
        mockMvc.perform(post("/api/partner/pickup-points")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Pickup point created successfully"));
    }

    @Test
    void testGetMyUsagePolicies() throws Exception {
        when(usagePolicyService.getPoliciesForPartner()).thenReturn(Collections.singletonList(new UsagePolicyResponse()));
        mockMvc.perform(get("/api/partner/usage-policies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Partner's custom usage policies retrieved successfully"));
    }

    @Test
    void testDeleteUsagePolicy() throws Exception {
        doNothing().when(usagePolicyService).deleteUsagePolicy(anyString());
        mockMvc.perform(delete("/api/partner/usage-policies/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Usage policy deleted successfully"));
    }

    @Test
    void testGetMyPickupPoints() throws Exception {
        when(pickupPointService.getPickupPointsForPartner()).thenReturn(Collections.singletonList(new PickupPointResponse()));
        mockMvc.perform(get("/api/partner/pickup-points"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Partner's pickup points retrieved successfully"));
    }

    @Test
    void testGetWithdrawableBalance() throws Exception {
        when(payoutService.getWithdrawableBalance()).thenReturn(new WithdrawableBalanceResponse());
        mockMvc.perform(get("/api/partner/payouts/balance"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Withdrawable balance retrieved successfully"));
    }
}