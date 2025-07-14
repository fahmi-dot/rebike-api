
package com.doaibu.rebikeapi.service.impl;

import com.doaibu.rebikeapi.constant.BikeStatus;
import com.doaibu.rebikeapi.constant.BookingStatus;
import com.doaibu.rebikeapi.constant.PaymentStatus;
import com.doaibu.rebikeapi.dto.request.CreatePaymentRequest;
import com.doaibu.rebikeapi.dto.request.TransactionRequest;
import com.doaibu.rebikeapi.dto.response.BookingResponse;
import com.doaibu.rebikeapi.dto.response.MidtransChargeResponse;
import com.doaibu.rebikeapi.entity.Bike;
import com.doaibu.rebikeapi.entity.Payment;
import com.doaibu.rebikeapi.entity.Transaction;
import com.doaibu.rebikeapi.entity.User;
import com.doaibu.rebikeapi.exception.CustomException;
import com.doaibu.rebikeapi.repository.BikeRepository;
import com.doaibu.rebikeapi.repository.PaymentRepository;
import com.doaibu.rebikeapi.repository.TransactionRepository;
import com.doaibu.rebikeapi.repository.UserRepository;
import com.doaibu.rebikeapi.service.MidtransService;
import com.doaibu.rebikeapi.util.TokenHolder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionServiceImplTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private MidtransService midtransService;

    @Mock
    private BikeRepository bikeRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private TokenHolder tokenHolder;

    @InjectMocks
    private TransactionServiceImpl transactionService;

    private TransactionRequest transactionRequest;
    private User customer;
    private Bike bike;
    private Transaction transaction;
    private MidtransChargeResponse midtransChargeResponse;

    @BeforeEach
    void setUp() {
        transactionRequest = new TransactionRequest();
        transactionRequest.setBikeID("bike1");
        transactionRequest.setStartDate(LocalDateTime.now().plusDays(1));
        transactionRequest.setEndDate(LocalDateTime.now().plusDays(2));
        transactionRequest.setPickupLatitude(-6.200000);
        transactionRequest.setPickupLongitude(106.816666);
        transactionRequest.setPickupAddress("Test Address");

        customer = new User();
        customer.setId("user1");
        customer.setUsername("customer");
        customer.setFirstName("Test");
        customer.setLastName("Customer");
        customer.setEmail("customer@example.com");

        bike = new Bike();
        bike.setId("bike1");
        bike.setStatus(BikeStatus.AVAILABLE);
        bike.setWeekdayPricePerDay(new BigDecimal("100000"));
        bike.setWeekendPricePerDay(new BigDecimal("120000"));

        transaction = new Transaction();
        transaction.setId("trans1");
        transaction.setTotalCost(new BigDecimal("100000"));

        midtransChargeResponse = new MidtransChargeResponse();
        midtransChargeResponse.setRedirectUrl("http://example.com/payment");
        midtransChargeResponse.setToken("payment-token");
    }

    @Test
    void testCreateBooking_Success() {
        when(tokenHolder.getUsername()).thenReturn("customer");
        when(userRepository.findByUsername("customer")).thenReturn(Optional.of(customer));
        when(bikeRepository.findById("bike1")).thenReturn(Optional.of(bike));
        when(transactionRepository.findConflictingTransactions(anyString(), any(LocalDateTime.class), any(LocalDateTime.class))).thenReturn(Collections.emptyList());
        when(transactionRepository.save(any(Transaction.class))).thenReturn(transaction);
        when(midtransService.createTransaction(any(CreatePaymentRequest.class))).thenReturn(midtransChargeResponse);
        when(paymentRepository.save(any(Payment.class))).thenAnswer(i -> i.getArguments()[0]);

        BookingResponse response = transactionService.createBooking(transactionRequest);

        assertNotNull(response);
        assertEquals("trans1", response.getTransactionId());
        assertEquals(PaymentStatus.PENDING, response.getPaymentStatus());
        assertEquals("http://example.com/payment", response.getRedirectUrl());
    }

    @Test
    void testCreateBooking_BikeNotAvailable() {
        bike.setStatus(BikeStatus.INACTIVE);
        when(tokenHolder.getUsername()).thenReturn("customer");
        when(userRepository.findByUsername("customer")).thenReturn(Optional.of(customer));
        when(bikeRepository.findById("bike1")).thenReturn(Optional.of(bike));

        assertThrows(CustomException.BadRequestException.class, () -> {
            transactionService.createBooking(transactionRequest);
        });
    }

    @Test
    void testCreateBooking_ConflictingTransaction() {
        when(tokenHolder.getUsername()).thenReturn("customer");
        when(userRepository.findByUsername("customer")).thenReturn(Optional.of(customer));
        when(bikeRepository.findById("bike1")).thenReturn(Optional.of(bike));
        when(transactionRepository.findConflictingTransactions(anyString(), any(LocalDateTime.class), any(LocalDateTime.class))).thenReturn(Collections.singletonList(new Transaction()));

        assertThrows(CustomException.ConflictException.class, () -> {
            transactionService.createBooking(transactionRequest);
        });
    }
}
