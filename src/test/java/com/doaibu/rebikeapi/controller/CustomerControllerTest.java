package com.doaibu.rebikeapi.controller;

import com.doaibu.rebikeapi.constant.BookingStatus;
import com.doaibu.rebikeapi.constant.PaymentStatus;
import com.doaibu.rebikeapi.constant.UserRole;
import com.doaibu.rebikeapi.dto.request.TransactionRequest;
import com.doaibu.rebikeapi.dto.response.BookingResponse;
import com.doaibu.rebikeapi.dto.response.TransactionDetailResponse;
import com.doaibu.rebikeapi.dto.response.other.CommonResponse;
import com.doaibu.rebikeapi.entity.*;
import com.doaibu.rebikeapi.repository.*;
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
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class CustomerControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UserRepository userRepository;
    @Autowired private RoleRepository roleRepository;
    @Autowired private PartnerRepository partnerRepository;
    @Autowired private BikeRepository bikeRepository;
    @Autowired private TransactionRepository transactionRepository;
    @Autowired private PaymentRepository paymentRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JwtUtil jwtUtil;

    private String customerToken;
    private User customer;
    private Bike bike;

    @BeforeEach
    void setUp() {
        paymentRepository.deleteAll();
        transactionRepository.deleteAll();
        bikeRepository.deleteAll();
        partnerRepository.deleteAll();
        userRepository.deleteAll();
        roleRepository.deleteAll();

        Role customerRole = roleRepository.save(Role.builder().name(UserRole.CUSTOMER).build());
        Role partnerRole = roleRepository.save(Role.builder().name(UserRole.PARTNER).build());

        customer = User.builder()
                .firstName("Customer")
                .email("customer@rebike.com")
                .username("customer")
                .password(passwordEncoder.encode("password"))
                .phoneNumber("081111111111") // Added phone number
                .roles(Set.of(customerRole))
                .isEmailVerified(true)
                .isEnabled(true)
                .build();
        userRepository.save(customer);
        customerToken = jwtUtil.generateToken(customer);

        User partnerUser = User.builder()
                .firstName("Partner")
                .email("partner@rebike.com")
                .username("partner")
                .password(passwordEncoder.encode("password"))
                .phoneNumber("082222222222") // Added phone number
                .roles(Set.of(partnerRole))
                .isEmailVerified(true)
                .isEnabled(true)
                .build();
        Partner partner = Partner.builder().user(partnerUser).isVerified(true).isActive(true).build();
        partnerUser.setPartnerDetail(partner);
        userRepository.save(partnerUser);

        bike = Bike.builder()
                .name("Honda Vario")
                .status(com.doaibu.rebikeapi.constant.BikeStatus.AVAILABLE)
                .partner(partnerUser)
                .weekdayPricePerDay(new BigDecimal("50000"))
                .weekendPricePerDay(new BigDecimal("60000"))
                .plateNumber("N 1234 ABC")
                .brand("Honda")
                .year(2022)
                .machineCapacity("150cc")
                .transmissionType("Automatic")
                .photoURL("http://photo.url")
                .build();
        bikeRepository.save(bike);
    }

    @Test
    void testCreateBookingSuccess() throws Exception {
        TransactionRequest request = new TransactionRequest(
                bike.getId(),
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(2),
                -7.97, 112.63,
                "Pickup Address"
        );

        mockMvc.perform(post("/api/customer/transactions")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andDo(result -> {
                    CommonResponse<BookingResponse> response = objectMapper.readValue(
                            result.getResponse().getContentAsString(), new TypeReference<>() {}
                    );
                    assertEquals("Booking created successfully", response.getMessage());
                    assertNotNull(response.getData().getTransactionId());

                    // Verify DB state
                    Optional<Transaction> createdTransaction = transactionRepository.findById(response.getData().getTransactionId());
                    assertTrue(createdTransaction.isPresent());
                    assertEquals(BookingStatus.PENDING, createdTransaction.get().getBookingStatus());
                    assertEquals(customer.getId(), createdTransaction.get().getCustomer().getId());
                });
    }

    @Test
    void testGetTransactionDetailsSuccess() throws Exception {
        // Create a transaction first
        Transaction transaction = Transaction.builder()
                .customer(customer)
                .bike(bike)
                .bookingStatus(BookingStatus.CONFIRMED)
                .paymentStatus(PaymentStatus.PAID)
                .startDate(LocalDateTime.now())
                .endDate(LocalDateTime.now().plusDays(1))
                .totalCost(new BigDecimal("50000"))
                .pickupLocationPoint(bike.getPartner().getPartnerDetail().getLocation())
                .pickupLocationAddress("Test")
                .baseCost(new BigDecimal("50000"))
                .additionalCosts(BigDecimal.ZERO)
                .build();
        transactionRepository.save(transaction);

        mockMvc.perform(get("/api/customer/transactions/" + transaction.getId())
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andDo(result -> {
                    CommonResponse<TransactionDetailResponse> response = objectMapper.readValue(
                            result.getResponse().getContentAsString(), new TypeReference<>() {}
                    );
                    assertEquals("Transaction details retrieved successfully", response.getMessage());
                    assertNotNull(response.getData());
                    assertEquals(transaction.getId(), response.getData().getTransactionID());
                    assertEquals(customer.getFirstName(), response.getData().getCustomer().getFirstName());
                });
    }

    @Test
    void testGetTransactionDetails_Forbidden() throws Exception {
        // FIX: Added missing non-null fields
        User anotherCustomer = userRepository.save(User.builder()
                .firstName("Another").email("another@rebike.com").username("another")
                .password(passwordEncoder.encode("p")).phoneNumber("083333333333") // Added phone number
                .roles(customer.getRoles())
                .build());
        Transaction transaction = transactionRepository.save(Transaction.builder()
                .customer(anotherCustomer)
                .bike(bike).bookingStatus(BookingStatus.CONFIRMED).paymentStatus(PaymentStatus.PAID).startDate(LocalDateTime.now())
                .endDate(LocalDateTime.now().plusDays(1)).totalCost(new BigDecimal("50000")).baseCost(BigDecimal.ZERO).additionalCosts(BigDecimal.ZERO).pickupLocationPoint(bike.getPartner().getPartnerDetail().getLocation()).pickupLocationAddress("Test")
                .build());

        mockMvc.perform(get("/api/customer/transactions/" + transaction.getId())
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isForbidden());
    }
}