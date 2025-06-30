package com.doaibu.rebikeapi.service.impl;

import com.doaibu.rebikeapi.constant.BikeStatus;
import com.doaibu.rebikeapi.constant.BookingStatus;
import com.doaibu.rebikeapi.constant.PaymentStatus;
import com.doaibu.rebikeapi.dto.request.TransactionRequest;
import com.doaibu.rebikeapi.dto.response.BikeResponse;
import com.doaibu.rebikeapi.dto.response.TransactionDetailResponse;
import com.doaibu.rebikeapi.dto.response.TransactionResponse;
import com.doaibu.rebikeapi.dto.response.UserResponse;
import com.doaibu.rebikeapi.entity.Bike;
import com.doaibu.rebikeapi.entity.Transaction;
import com.doaibu.rebikeapi.entity.User;
import com.doaibu.rebikeapi.repository.BikeRepository;
import com.doaibu.rebikeapi.repository.TransactionRepository;
import com.doaibu.rebikeapi.repository.UserRepository;
import com.doaibu.rebikeapi.service.TransactionService;
import com.doaibu.rebikeapi.util.TokenHolder;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final BikeRepository bikeRepository;
    private final UserRepository userRepository;
    private final TokenHolder tokenHolder;

    @Override
    @Transactional
    public TransactionDetailResponse createBooking(TransactionRequest request) {
        User customer = userRepository.findByUsername(tokenHolder.getUsername())
                .orElseThrow(() -> new RuntimeException("Partner not found"));
        Bike bike = bikeRepository.findById(request.getBikeID().toString())
                .orElseThrow(() -> new RuntimeException("Bike not found"));

        if (bike.getStatus() != BikeStatus.AVAILABLE) {
            throw new RuntimeException("Bike is not available for booking");
        }

        long days = ChronoUnit.DAYS.between(request.getStartDate(), request.getEndDate()) + 1;
        BigDecimal baseCost = bike.getWeekdayPricePerDay().multiply(BigDecimal.valueOf(days));

        Transaction transaction = Transaction.builder()
                .bike(bike)
                .customer(customer)
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .baseCost(baseCost)
                .additionalCosts(baseCost)
                .totalCost(baseCost)
                .paymentStatus(PaymentStatus.UNPAID)
                .bookingStatus(BookingStatus.PENDING)
                .paymentProofUrl(null)
                .build();

        transactionRepository.save(transaction);
        return mapToTransactionDetailedResponse(transaction);
    }

    @Override
    public List<TransactionResponse> getTransactionHistory() {
        User customer = userRepository.findByUsername(tokenHolder.getUsername())
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        return transactionRepository.findByCustomer(customer).stream()
                .map(this::mapToTransactionResponse)
                .collect(Collectors.toList());
    }

    @Override
    public TransactionDetailResponse getTransactionDetails(String transactionId) {
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));
        return mapToTransactionDetailedResponse(transaction);
    }

    @Transactional
    @Override
    public void uploadPaymentProof(String transactionId, String paymentProofUrl) {
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));
        transaction.setPaymentStatus(PaymentStatus.PENDING_CONFIRMATION);
        transactionRepository.save(transaction);
    }

    @Override
    @Transactional
    public void verifyPayment(String transactionId, boolean isValid, String reason) {
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

        if (isValid) {
            transaction.setPaymentStatus(PaymentStatus.PAID);
            transaction.setBookingStatus(BookingStatus.CONFIRMED);
        } else {
            transaction.setPaymentStatus(PaymentStatus.REFUNDED);
            transaction.setBookingStatus(BookingStatus.CANCELLED);
        }
        transactionRepository.save(transaction);
    }

    @Override
    public List<TransactionDetailResponse> getTransactionsForPartner() {
        User partner = userRepository.findByUsername(tokenHolder.getUsername())
                .orElseThrow(() -> new RuntimeException("Partner not found"));

        return transactionRepository.findByBike_Partner(partner).stream()
                .map(this::mapToTransactionDetailedResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<TransactionDetailResponse> getAllTransactions() {
        return transactionRepository.findAll().stream()
                .map(this::mapToTransactionDetailedResponse)
                .collect(Collectors.toList());
    }

    private TransactionResponse mapToTransactionResponse(Transaction transaction) {
        return TransactionResponse.builder()
                .transactionID(transaction.getId())
                .startDate(transaction.getStartDate())
                .endDate(transaction.getEndDate())
                .baseCost(transaction.getBaseCost())
                .totalCost(transaction.getTotalCost())
                .paymentStatus(transaction.getPaymentStatus())
                .bookingStatus(transaction.getBookingStatus())
                .build();
    }

    private TransactionDetailResponse mapToTransactionDetailedResponse(Transaction transaction) {
        return TransactionDetailResponse.builder()
                .transactionID(transaction.getId())
                .startDate(transaction.getStartDate())
                .endDate(transaction.getEndDate())
                .baseCost(transaction.getBaseCost())
                .totalCost(transaction.getTotalCost())
                .paymentStatus(transaction.getPaymentStatus())
                .bookingStatus(transaction.getBookingStatus())
                .bike(mapToBikeResponse(transaction.getBike()))
                .customer(mapToUserResponse(transaction.getCustomer()))
                .build();
    }

    private BikeResponse mapToBikeResponse(Bike bike) {
        return BikeResponse.builder()
                .bikeID(bike.getId())
                .brand(bike.getBrand())
                .build();
    }

    private UserResponse mapToUserResponse(User user) {
        return UserResponse.builder()
                .userID(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .build();
    }
}