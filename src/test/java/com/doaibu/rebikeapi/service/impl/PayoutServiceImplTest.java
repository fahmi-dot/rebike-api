
package com.doaibu.rebikeapi.service.impl;

import com.doaibu.rebikeapi.constant.PayoutStatus;
import com.doaibu.rebikeapi.dto.request.PayoutRequest;
import com.doaibu.rebikeapi.dto.response.PayoutResponse;
import com.doaibu.rebikeapi.dto.response.WithdrawableBalanceResponse;
import com.doaibu.rebikeapi.entity.Partner;
import com.doaibu.rebikeapi.entity.Payout;
import com.doaibu.rebikeapi.entity.SystemConfiguration;
import com.doaibu.rebikeapi.entity.User;
import com.doaibu.rebikeapi.exception.CustomException;
import com.doaibu.rebikeapi.repository.PayoutRepository;
import com.doaibu.rebikeapi.repository.SystemConfigurationRepository;
import com.doaibu.rebikeapi.repository.TransactionRepository;
import com.doaibu.rebikeapi.repository.UserRepository;
import com.doaibu.rebikeapi.service.PayoutService;
import com.doaibu.rebikeapi.util.TokenHolder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PayoutServiceImplTest {

    @Mock
    private PayoutRepository payoutRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private SystemConfigurationRepository systemConfigRepository;

    @Mock
    private TokenHolder tokenHolder;

    @InjectMocks
    private PayoutServiceImpl payoutService;

    private User partnerUser;
    private Partner partnerDetails;
    private PayoutRequest payoutRequest;

    @BeforeEach
    void setUp() {
        partnerUser = new User();
        partnerUser.setId("partner1");
        partnerUser.setUsername("partner");

        partnerDetails = new Partner();
        partnerDetails.setVerified(true);
        partnerDetails.setBankName("BCA");
        partnerDetails.setBankAccountNumber("1234567890");
        partnerUser.setPartnerDetail(partnerDetails);

        payoutRequest = new PayoutRequest();
        payoutRequest.setAmount(new BigDecimal("50000"));

        ReflectionTestUtils.setField(payoutService, "minPayoutAmount", new BigDecimal("10000"));
    }

    @Test
    void testRequestPayout_Success() {
        PayoutService spyPayoutService = Mockito.spy(payoutService);

        WithdrawableBalanceResponse balanceResponse = new WithdrawableBalanceResponse();
        ReflectionTestUtils.setField(balanceResponse, "withdrawableAmount", new BigDecimal("100000"));

        Mockito.doReturn(balanceResponse).when(spyPayoutService).getWithdrawableBalance();

        when(tokenHolder.getUsername()).thenReturn("partner");
        when(userRepository.findByUsername("partner")).thenReturn(Optional.of(partnerUser));
        when(payoutRepository.save(any(Payout.class))).thenAnswer(i -> i.getArguments()[0]);

        PayoutResponse response = spyPayoutService.requestPayout(payoutRequest);

        assertNotNull(response);
        assertEquals(new BigDecimal("50000"), response.getAmount());
        assertEquals(PayoutStatus.PENDING, response.getStatus());
    }

    @Test
    void testRequestPayout_InsufficientBalance() {
        PayoutService spyPayoutService = Mockito.spy(payoutService);

        WithdrawableBalanceResponse balanceResponse = new WithdrawableBalanceResponse();
        ReflectionTestUtils.setField(balanceResponse, "withdrawableAmount", new BigDecimal("40000"));

        Mockito.doReturn(balanceResponse).when(spyPayoutService).getWithdrawableBalance();

        when(tokenHolder.getUsername()).thenReturn("partner");
        when(userRepository.findByUsername("partner")).thenReturn(Optional.of(partnerUser));

        assertThrows(CustomException.BadRequestException.class, () -> {
            spyPayoutService.requestPayout(payoutRequest);
        });
    }

    @Test
    void testRequestPayout_MinimumAmountNotMet() {
        payoutRequest.setAmount(new BigDecimal("5000"));

        PayoutService spyPayoutService = Mockito.spy(payoutService);

        WithdrawableBalanceResponse balanceResponse = new WithdrawableBalanceResponse();
        ReflectionTestUtils.setField(balanceResponse, "withdrawableAmount", new BigDecimal("100000"));

        Mockito.doReturn(balanceResponse).when(spyPayoutService).getWithdrawableBalance();

        when(tokenHolder.getUsername()).thenReturn("partner");
        when(userRepository.findByUsername("partner")).thenReturn(Optional.of(partnerUser));

        assertThrows(CustomException.BadRequestException.class, () -> {
            spyPayoutService.requestPayout(payoutRequest);
        });
    }

    @Test
    void testRequestPayout_UnverifiedPartner() {
        partnerDetails.setVerified(false);

        when(tokenHolder.getUsername()).thenReturn("partner");
        when(userRepository.findByUsername("partner")).thenReturn(Optional.of(partnerUser));

        assertThrows(CustomException.AuthorizationException.class, () -> {
            payoutService.requestPayout(payoutRequest);
        });
    }
}
