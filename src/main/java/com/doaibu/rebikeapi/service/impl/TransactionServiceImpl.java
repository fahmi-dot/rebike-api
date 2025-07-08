package com.doaibu.rebikeapi.service.impl;

import com.doaibu.rebikeapi.constant.BikeStatus;
import com.doaibu.rebikeapi.constant.BookingStatus;
import com.doaibu.rebikeapi.constant.PaymentStatus;
import com.doaibu.rebikeapi.dto.request.CreatePaymentRequest;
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
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.format.TextStyle;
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
    public void processSuccessfulPayment(String transactionId) {
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("Transaction not found..."));

        if (transaction.getPaymentStatus() == PaymentStatus.PAID) {
            return;
        }

        transaction.setPaymentStatus(PaymentStatus.PAID);
        transaction.setBookingStatus(BookingStatus.CONFIRMED);

        transactionRepository.save(transaction);

        try {
            User partner = transaction.getBike().getPartner();
            if (partner.getFcmToken() != null && !partner.getFcmToken().isEmpty()) {
                notificationService.sendNotification(
                        partner.getFcmToken(),
                        "✅ Booking Baru Diterima!",
                        "Pembayaran untuk motor " + transaction.getBike().getName() + " telah lunas. Pesanan telah dikonfirmasi.",
                        Map.of("transactionId", transaction.getId(), "screen", "TransactionDetail")
                );
            }
        } catch (Exception e) {
            System.err.println("Gagal mengirim notifikasi pembayaran berhasil ke partner: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public void processFailedOrCancelledPayment(String transactionId) {
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("Transaction not found for failed payment processing. ID: " + transactionId));

        if (transaction.getBookingStatus() != BookingStatus.PENDING) {
            return;
        }

        transaction.setBookingStatus(BookingStatus.CANCELLED);
        transactionRepository.save(transaction);
    }

    private BigDecimal calculateTotalCost(Bike bike, LocalDateTime start, LocalDateTime end) {
        BigDecimal totalCost = BigDecimal.ZERO;
        LocalDate currentDate = start.toLocalDate();
        LocalDate endDate = end.toLocalDate();

        while (!currentDate.isAfter(endDate)) {
            DayOfWeek day = currentDate.getDayOfWeek();
            if (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY) {
                totalCost = totalCost.add(bike.getWeekendPricePerDay());
            } else {
                totalCost = totalCost.add(bike.getWeekdayPricePerDay());
            }
            currentDate = currentDate.plusDays(1);
        }
        return totalCost;
    }

    @Override
    @Transactional
    public MidtransChargeResponse createBooking(TransactionRequest request) {
        try {
            if (request.getStartDate() == null || request.getEndDate() == null) {
                throw new CustomException.BadRequestException("Start date and end date are required.");
            }
            if (request.getStartDate().isBefore(LocalDateTime.now().minusMinutes(5))) {
                throw new CustomException.BadRequestException("Booking start date cannot be in the past.");
            }
            if (request.getEndDate().isBefore(request.getStartDate())) {
                throw new CustomException.BadRequestException("End date must be after the start date.");
            }

            User customer = userRepository.findByUsername(tokenHolder.getUsername())
                    .orElseThrow(() -> new CustomException.ResourceNotFoundException("Customer not found."));
            Bike bike = bikeRepository.findById(request.getBikeID())
                    .orElseThrow(() -> new CustomException.ResourceNotFoundException("Bike not found."));

            if (bike.getStatus() == BikeStatus.INACTIVE) {
                throw new CustomException.BadRequestException("This bike is currently inactive and cannot be booked.");
            }

            List<Transaction> conflictingTransactions = transactionRepository.findConflictingTransactions(
                    bike.getId(),
                    request.getStartDate(),
                    request.getEndDate()
            );

            if (!conflictingTransactions.isEmpty()) {
                throw new CustomException.ConflictException("Sorry, this bike is already booked or in the process of being booked for the selected dates.");
            }

            BigDecimal totalCost = calculateTotalCost(bike, request.getStartDate(), request.getEndDate());

            Transaction transaction = Transaction.builder()
                    .bike(bike)
                    .customer(customer)
                    .startDate(request.getStartDate())
                    .endDate(request.getEndDate())
                    .baseCost(totalCost)
                    .additionalCosts(BigDecimal.ZERO)
                    .totalCost(totalCost)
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
                    .bank("BRI")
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
                    .amount(totalCost)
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
        User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("Transaction not found."));

        boolean isAdmin = currentUser.getAuthorities().stream()
                .anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals("ROLE_ADMIN"));

        if (isAdmin) {
            return mapToTransactionDetailedResponse(transaction);
        }

        boolean isOwnerCustomer = transaction.getCustomer().getId().equals(currentUser.getId());
        boolean isOwnerPartner = transaction.getBike().getPartner().getId().equals(currentUser.getId());

        if (!isOwnerCustomer && !isOwnerPartner) {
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
        if (isValid) {
            processSuccessfulPayment(transactionId);
        } else {
            Transaction transaction = transactionRepository.findById(transactionId)
                    .orElseThrow(() -> new CustomException.ResourceNotFoundException("Transaction not found."));
            transaction.setPaymentStatus(PaymentStatus.EXPIRED);
            transactionRepository.save(transaction);
            processFailedOrCancelledPayment(transactionId);
        }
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

        if (transaction.getPaymentStatus() != PaymentStatus.PAID) {
            throw new CustomException.BadRequestException("Cannot confirm a transaction that has not been paid.");
        }

        if (status != BookingStatus.CONFIRMED && status != BookingStatus.COMPLETED) {
            throw new CustomException.BadRequestException("Partners can only confirm or complete a transaction.");
        }

        transaction.setBookingStatus(status);
        if (status == BookingStatus.COMPLETED) {
            Bike bike = transaction.getBike();
            bike.setStatus(BikeStatus.AVAILABLE);
            bikeRepository.save(bike);
        }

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