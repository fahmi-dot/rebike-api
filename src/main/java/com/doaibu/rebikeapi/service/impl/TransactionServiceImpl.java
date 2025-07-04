package com.doaibu.rebikeapi.service.impl;

import com.doaibu.rebikeapi.constant.BikeStatus;
import com.doaibu.rebikeapi.constant.BookingStatus;
import com.doaibu.rebikeapi.constant.PaymentStatus;
import com.doaibu.rebikeapi.dto.request.CreatePaymentRequest;
import com.doaibu.rebikeapi.dto.request.CreateTransactionRequest;
import com.doaibu.rebikeapi.dto.request.TransactionRequest;
import com.doaibu.rebikeapi.dto.response.*;
import com.doaibu.rebikeapi.dto.response.other.PagedResponse;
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
import com.doaibu.rebikeapi.service.NotificationService;
import com.doaibu.rebikeapi.service.TransactionService;
import com.doaibu.rebikeapi.util.TokenHolder;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.format.TextStyle;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final PaymentRepository paymentRepository;
    private final MidtransService midtransService;
    private final BikeRepository bikeRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    private final TokenHolder tokenHolder;
    
    @Override
    @Transactional
    public TransactionDetailResponse createTransaction(CreateTransactionRequest request) {
        String customerEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        User customer = userRepository.findByEmail(customerEmail)
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("Customer not found"));
        Bike bike = bikeRepository.findById(request.getBikeId())
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("Bike not found"));
        BigDecimal totalPrice = bike.getWeekdayPricePerDay().multiply(new BigDecimal(request.getDurationInDays()));

        Transaction transaction = Transaction.builder()
                .customer(customer)
                .bike(bike)
                .bookingDate(LocalDateTime.now())
                .startDate(request.getStartDate())
                .endDate(request.getStartDate().plusDays(request.getDurationInDays()))
                .totalCost(totalPrice)
                .bookingStatus(BookingStatus.PENDING)
                .build();
        Transaction savedTransaction = transactionRepository.save(transaction);

        try {
            User partner = bike.getPartner();
            if (partner.getFcmToken() != null && !partner.getFcmToken().isEmpty()) {
                notificationService.sendNotification(
                        partner.getFcmToken(),
                        "🔔 Pesanan Baru Masuk!",
                        "Anda mendapatkan pesanan baru untuk " + bike.getName() + " dari " + customer.getFirstName(),
                        Map.of("transactionId", savedTransaction.getId(), "screen", "TransactionManagement")
                );
            }
        } catch (Exception e) {
            System.err.println("Gagal mengirim notifikasi pesanan baru ke mitra: " + e.getMessage());
        }

        return mapToTransactionDetailResponse(savedTransaction);
    }

    @Override
    @Transactional
    public MidtransChargeResponse createBooking(TransactionRequest request) {
        try {
            User customer = userRepository.findByUsername(tokenHolder.getUsername())
                    .orElseThrow(() -> new CustomException.ResourceNotFoundException("Customer not found."));
            Bike bike = bikeRepository.findById(request.getBikeID())
                    .orElseThrow(() -> new CustomException.ResourceNotFoundException("Bike not found."));
            if (bike.getStatus() != BikeStatus.AVAILABLE) {
                throw new CustomException.BadRequestException("Bike is not available for booking.");
            }

            long days = ChronoUnit.DAYS.between(request.getStartDate(), request.getEndDate()) + 1;
            BigDecimal baseCost = bike.getWeekdayPricePerDay().multiply(BigDecimal.valueOf(days));

            Transaction transaction = Transaction.builder()
                    .bike(bike)
                    .customer(customer)
                    .startDate(request.getStartDate())
                    .endDate(request.getEndDate())
                    .baseCost(baseCost)
                    .additionalCosts(BigDecimal.ZERO)
                    .totalCost(baseCost)
                    .bookingStatus(BookingStatus.PENDING)
                    .paymentStatus(PaymentStatus.PENDING)
                    .build();

            transactionRepository.save(transaction);

            String orderId = "INV-RBK-" + transaction.getId();
            CreatePaymentRequest payRequest = CreatePaymentRequest.builder()
                    .orderId(orderId)
                    .grossAmount(transaction.getTotalCost())
                    .customerName(customer.getFirstName() + " " + customer.getLastName())
                    .customerEmail(customer.getEmail())
                    .bank("BRI") // remove for integration with fe
                    .build();
            MidtransChargeResponse response = midtransService.createTransaction(payRequest);

            String bank = null;
            String vaNumber = null;
            if (response.getVaNumbers() instanceof List<?> vaList && !vaList.isEmpty()) {
                Object vaObj = vaList.get(0);
                if (vaObj instanceof Map<?, ?> map) {
                    bank = (String) map.get("bank");
                    vaNumber = (String) map.get("va_number");
                }
            }

            Payment payment = Payment.builder()
                    .orderId(orderId)
                    .status(PaymentStatus.PENDING)
                    .paymentType(response.getPaymentType())
                    .amount(baseCost)
                    .bank(bank)
                    .vaNumber(vaNumber)
                    .snapUrl(response.getRedirectUrl())
                    .transaction(transaction)
                    .build();

            paymentRepository.save(payment);
            return response;
        } catch (ObjectOptimisticLockingFailureException e) {
            throw new CustomException.ConflictException("Sorry, this bike has just been reserved by someone else.");
        }
    }

    @Override
    public PagedResponse<TransactionDetailResponse> getAllTransactions(Pageable pageable) {
        Page<Transaction> transactionPage = transactionRepository.findAll(pageable);
        List<TransactionDetailResponse> transactionResponses = transactionPage.stream()
                .map(this::mapToTransactionDetailedResponse)
                .collect(Collectors.toList());
        return PagedResponse.<TransactionDetailResponse>builder()
                .data(transactionResponses)
                .page(transactionPage.getNumber())
                .size(transactionPage.getSize())
                .totalElements(transactionPage.getTotalElements())
                .totalPages(transactionPage.getTotalPages())
                .build();
    }

    @Override
    public List<TransactionResponse> getTransactionHistory() {
        User customer = userRepository.findByUsername(tokenHolder.getUsername())
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("Customer not found."));
        return transactionRepository.findByCustomer(customer).stream()
                .map(this::mapToTransactionResponse)
                .collect(Collectors.toList());
    }

    @Override
    public TransactionDetailResponse getTransactionDetails(String transactionId) {
        User currentUser = userRepository.findByUsername(tokenHolder.getUsername())
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("User not found."));

        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("Transaction not found."));

        boolean isCustomer = transaction.getCustomer().getId().equals(currentUser.getId());
        boolean isPartner = transaction.getBike().getPartner().getId().equals(currentUser.getId());

        if (!isCustomer && !isPartner) {
            throw new CustomException.AuthorizationException("You are not authorized to view this transaction.");
        }

        return mapToTransactionDetailedResponse(transaction);
    }

    @Override
    public List<TransactionDetailResponse> getTransactionsForPartner() {
        User partner = userRepository.findByUsername(tokenHolder.getUsername())
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("Partner not found."));
        return transactionRepository.findByBike_Partner(partner).stream()
                .map(this::mapToTransactionDetailedResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void verifyPayment(String transactionId, boolean isValid, String reason) {
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("Transaction not found."));
        if (isValid) {
            transaction.setPaymentStatus(PaymentStatus.PAID);
            transaction.setBookingStatus(BookingStatus.CONFIRMED);
        } else {
            transaction.setPaymentStatus(PaymentStatus.EXPIRED);
            transaction.setBookingStatus(BookingStatus.CANCELLED);
        }

        transactionRepository.save(transaction);
    }

    @Transactional
    @Override
    public void uploadPaymentProof(String transactionId, String paymentProofUrl) {
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("Transaction not found."));
        transaction.setPaymentStatus(PaymentStatus.PENDING);
        transactionRepository.save(transaction);
    }

    @Override
    @Transactional
    public void confirmTransaction(String transactionId, BookingStatus status) {
        User partner = userRepository.findByUsername(tokenHolder.getUsername())
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("Partner not found."));
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("Transaction not found."));
        if (!Objects.equals(transaction.getBike().getPartner().getId(), partner.getId())) {
            throw new CustomException.AuthorizationException("You are not authorized to modify this transaction.");
        }

        if (transaction.getBookingStatus() != BookingStatus.PENDING) {
            throw new CustomException.BadRequestException("Only pending transactions can be confirmed or cancelled.");
        }

        transaction.setBookingStatus(status);
        Transaction savedTransaction = transactionRepository.save(transaction);
        try {
            User customer = savedTransaction.getCustomer();
            if (customer.getFcmToken() != null && !customer.getFcmToken().isEmpty()) {
                String title = "";
                String body = "";

                if (savedTransaction.getBookingStatus() == BookingStatus.CONFIRMED) {
                    title = "✅ Order Dikonfirmasi!";
                    body = "Pesanan Anda untuk sepeda '" + savedTransaction.getBike().getName() + "' telah diterima.";
                } else if (savedTransaction.getBookingStatus() == BookingStatus.CANCELLED) {
                    title = "❌ Order Dibatalkan";
                    body = "Pesanan Anda untuk sepeda '" + savedTransaction.getBike().getName() + "' telah dibatalkan oleh partner.";
                }

                if (!title.isEmpty()) {
                    notificationService.sendNotification(
                            customer.getFcmToken(), title, body,
                            Map.of("transactionId", savedTransaction.getId(), "screen", "TransactionDetail")
                    );
                }
            }
        } catch (Exception e) {
            System.err.println("Gagal mengirim notifikasi konfirmasi ke pelanggan: " + e.getMessage());
        }
    }

    private TransactionDetailResponse mapToTransactionDetailResponse(Transaction transaction) {
        return new TransactionDetailResponse();
    }

    @Override
    public FinancialSummaryResponse getFinancialSummaryForPartner() {
        User partner = userRepository.findByUsername(tokenHolder.getUsername())
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("Partner not found."));
        List<Transaction> transactions = transactionRepository.findByBike_Partner(partner);

        BigDecimal totalRevenue = transactions.stream()
                .filter(t -> t.getBookingStatus() == BookingStatus.COMPLETED)
                .map(Transaction::getTotalCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        int totalCompleted = (int) transactions.stream()
                .filter(t -> t.getBookingStatus() == BookingStatus.COMPLETED)
                .count();
        int totalPending = (int) transactions.stream()
                .filter(t -> t.getBookingStatus() == BookingStatus.PENDING)
                .count();
        return FinancialSummaryResponse.builder()
                .totalRevenue(totalRevenue)
                .totalCompletedTransactions(totalCompleted)
                .totalPendingTransactions(totalPending)
                .build();
    }

    @Override
    public RevenueTrendResponse getRevenueTrendForPartner() {
        User partner = userRepository.findByUsername(tokenHolder.getUsername())
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("Partner not found."));
        List<Transaction> transactions = transactionRepository.findByBike_Partner(partner);

        Map<Month, BigDecimal> monthlyRevenue = transactions.stream()
                .filter(t -> t.getBookingStatus() == BookingStatus.COMPLETED && t.getStartDate().getYear() == LocalDate.now().getYear())
                .collect(Collectors.groupingBy(
                        t -> t.getStartDate().getMonth(),
                        Collectors.mapping(Transaction::getTotalCost, Collectors.reducing(BigDecimal.ZERO, BigDecimal::add))
                ));
        List<String> labels = new ArrayList<>();
        List<BigDecimal> data = new ArrayList<>();
        LocalDate currentDate = LocalDate.now();
        for (int i = 5; i >= 0; i--) {
            Month month = currentDate.minusMonths(i).getMonth();
            String monthLabel = month.getDisplayName(TextStyle.SHORT, new Locale("id", "ID"));
            labels.add(monthLabel);
            data.add(monthlyRevenue.getOrDefault(month, BigDecimal.ZERO));
        }

        return RevenueTrendResponse.builder()
                .labels(labels)
                .data(data)
                .build();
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
                .name(bike.getName())
                .brand(bike.getBrand())
                .weekdayPricePerDay(bike.getWeekdayPricePerDay())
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