package com.doaibu.rebikeapi.controller;

import com.doaibu.rebikeapi.dto.request.*;
import com.doaibu.rebikeapi.dto.response.*;
import com.doaibu.rebikeapi.dto.response.other.PagedResponse;
import com.doaibu.rebikeapi.service.*;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdminController.class)
public class AdminControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean private UserService userService;
    @MockBean private TransactionService transactionService;
    @MockBean private PickupPointService pickupPointService;
    @MockBean private PayoutService payoutService;
    @MockBean private AdminDashboardService adminDashboardService;
    @MockBean private FraudDetectionService fraudDetectionService;
    @MockBean private BusinessInsightService businessInsightService;
    @MockBean private AuthService authService;
    @MockBean private UsagePolicyService usagePolicyService;
    @MockBean private PlatformFinanceService platformFinanceService;

    @Test
    void testGetAllUsagePolicies() throws Exception {
        when(usagePolicyService.getAllUsagePolicies()).thenReturn(Collections.singletonList(new UsagePolicyResponse()));
        mockMvc.perform(get("/api/admin/usage-policies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("All usage policies retrieved successfully."));
    }

    @Test
    void testCreateUsagePolicy() throws Exception {
        UsagePolicyRequest request = new UsagePolicyRequest("title");
        when(usagePolicyService.createUsagePolicy(any(UsagePolicyRequest.class))).thenReturn(new UsagePolicyResponse());
        mockMvc.perform(post("/api/admin/usage-policies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Usage policy created successfully."));
    }

    @Test
    void testUpdateUsagePolicy() throws Exception {
        UsagePolicyRequest request = new UsagePolicyRequest("title");
        when(usagePolicyService.updateUsagePolicy(anyString(), any(UsagePolicyRequest.class))).thenReturn(new UsagePolicyResponse());
        mockMvc.perform(put("/api/admin/usage-policies/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Usage policy updated successfully."));
    }

    @Test
    void testDeleteUsagePolicy() throws Exception {
        doNothing().when(usagePolicyService).deleteUsagePolicy(anyString());
        mockMvc.perform(delete("/api/admin/usage-policies/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Usage policy deleted successfully."));
    }

    @Test
    void testGetAllUsers() throws Exception {
        PagedResponse<UserResponse> pagedResponse = new PagedResponse<>(Collections.singletonList(new UserResponse()), 1, 1, 0, 1);
        when(userService.getAllUsers(any(Pageable.class))).thenReturn(pagedResponse);
        mockMvc.perform(get("/api/admin/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("All users retrieved successfully."));
    }

    @Test
    void testGetUserById() throws Exception {
        when(userService.getUserByProp(anyString())).thenReturn(new UserResponse());
        mockMvc.perform(get("/api/admin/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("User details retrieved successfully."));
    }

    @Test
    void testUpdateUserStatus() throws Exception {
        doNothing().when(userService).updateUserStatus(anyString(), any(Boolean.class));
        mockMvc.perform(patch("/api/admin/users/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("isEnabled", true))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("User status updated successfully."));
    }

    @Test
    void testGetAllPartners() throws Exception {
        PagedResponse<AdminPartnerResponse> pagedResponse = new PagedResponse<>(Collections.singletonList(new AdminPartnerResponse()), 1, 1, 0, 1);
        when(userService.getAllPartners(any(Pageable.class))).thenReturn(pagedResponse);
        mockMvc.perform(get("/api/admin/partners"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("All partners retrieved successfully."));
    }

    @Test
    void testGetPartnerById() throws Exception {
        when(userService.getPartnerByProp(anyString())).thenReturn(new AdminPartnerResponse());
        mockMvc.perform(get("/api/admin/partners/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Partner details retrieved successfully."));
    }

    @Test
    void testSuspendUser() throws Exception {
        SuspendUserRequest request = new SuspendUserRequest("reason");
        doNothing().when(userService).suspendUser(anyString(), any(SuspendUserRequest.class));
        mockMvc.perform(patch("/api/admin/users/1/suspend")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("User suspended successfully."));
    }

    @Test
    void testVerifyPartner() throws Exception {
        doNothing().when(userService).verifyPartner(anyString(), any(Boolean.class));
        mockMvc.perform(patch("/api/admin/partners/1/verify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("isVerified", true))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Partner verification status updated successfully."));
    }

    @Test
    void testGetAllTransactions() throws Exception {
        PagedResponse<TransactionDetailResponse> pagedResponse = new PagedResponse<>(Collections.singletonList(new TransactionDetailResponse()), 1, 1, 0, 1);
        when(transactionService.getAllTransactions(any(Pageable.class))).thenReturn(pagedResponse);
        mockMvc.perform(get("/api/admin/transactions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("All transactions retrieved successfully."));
    }

    @Test
    void testGetTransactionById() throws Exception {
        when(transactionService.getTransactionDetails(anyString())).thenReturn(new TransactionDetailResponse());
        mockMvc.perform(get("/api/admin/transactions/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Transaction details retrieved successfully."));
    }

    @Test
    void testGetTransactionByPartnerId() throws Exception {
        PagedResponse<TransactionDetailResponse> pagedResponse = new PagedResponse<>(Collections.singletonList(new TransactionDetailResponse()), 1, 1, 0, 1);
        when(transactionService.getTransactionDetailsByPartnerId(anyString(), any(Pageable.class))).thenReturn(pagedResponse);
        mockMvc.perform(get("/api/admin/transactions/partner/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Transaction details retrieved successfully."));
    }

    @Test
    void testVerifyPayment() throws Exception {
        VerifyPaymentRequest request = new VerifyPaymentRequest(true, "reason");
        doNothing().when(transactionService).verifyPayment(anyString(), any(Boolean.class), anyString());
        mockMvc.perform(post("/api/admin/transactions/1/verify-payment")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Payment verification processed."));
    }

    @Test
    void testCreatePickupPoint() throws Exception {
        PickupPointRequest request = new PickupPointRequest();
        when(pickupPointService.createPickupPoint(any(PickupPointRequest.class))).thenReturn(new PickupPointResponse());
        mockMvc.perform(post("/api/admin/pickup-points")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Pickup point created successfully."));
    }

    @Test
    void testUpdatePickupPoint() throws Exception {
        PickupPointRequest request = new PickupPointRequest();
        when(pickupPointService.updatePickupPoint(anyString(), any(PickupPointRequest.class))).thenReturn(new PickupPointResponse());
        mockMvc.perform(put("/api/admin/pickup-points/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Pickup point updated successfully."));
    }

    @Test
    void testDeletePickupPoint() throws Exception {
        doNothing().when(pickupPointService).deletePickupPoint(anyString());
        mockMvc.perform(delete("/api/admin/pickup-points/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Pickup point deleted successfully."));
    }

    @Test
    void testGetAllPayouts() throws Exception {
        when(payoutService.getAllPayouts()).thenReturn(Collections.singletonList(new PayoutResponse()));
        mockMvc.perform(get("/api/admin/payouts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("All payout requests retrieved."));
    }

    @Test
    void testProcessPayout() throws Exception {
        ProcessPayoutRequest request = new ProcessPayoutRequest();
        doNothing().when(payoutService).processPayout(anyString(), any(ProcessPayoutRequest.class));
        mockMvc.perform(post("/api/admin/payouts/1/process")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Payout processed successfully."));
    }

    @Test
    void testGetDashboardSummary() throws Exception {
        when(adminDashboardService.getDashboardSummary()).thenReturn(new DashboardSummaryResponse());
        mockMvc.perform(get("/api/admin/dashboard/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Dashboard summary retrieved successfully."));
    }

    @Test
    void testGetFraudAlerts() throws Exception {
        when(fraudDetectionService.getFlaggedTransactions()).thenReturn(Collections.singletonList(new FlaggedTransactionResponse()));
        mockMvc.perform(get("/api/admin/fraud-alerts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Fraud alerts retrieved successfully."));
    }

    @Test
    void testGetBusinessRecommendations() throws Exception {
        when(businessInsightService.generateRecommendations()).thenReturn(Collections.singletonList(new BusinessRecommendationResponse()));
        mockMvc.perform(get("/api/admin/recommendations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Business recommendations retrieved successfully."));
    }

    @Test
    void testGetPlatformBalance() throws Exception {
        when(platformFinanceService.getPlatformBalance()).thenReturn(new PlatformBalanceResponse());
        mockMvc.perform(get("/api/admin/platform-finance/balance"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Platform financial balance retrieved successfully"));
    }

    @Test
    void testWithdrawPlatformEarnings() throws Exception {
        PlatformPayoutRequest request = new PlatformPayoutRequest();
        when(platformFinanceService.performPlatformPayout(any(PlatformPayoutRequest.class))).thenReturn(new PlatformPayoutResponse());
        mockMvc.perform(post("/api/admin/platform-finance/withdraw")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Platform payout recorded successfully"));
    }

    @Test
    void testGetPlatformPayoutHistory() throws Exception {
        when(platformFinanceService.getPlatformPayoutHistory()).thenReturn(Collections.singletonList(new PlatformPayoutResponse()));
        mockMvc.perform(get("/api/admin/platform-finance/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Platform payout history retrieved successfully"));
    }
}