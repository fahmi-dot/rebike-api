package com.doaibu.rebikeapi.service.impl;

import com.doaibu.rebikeapi.constant.BikeStatus;
import com.doaibu.rebikeapi.constant.BookingStatus;
import com.doaibu.rebikeapi.constant.PaymentStatus;
import com.doaibu.rebikeapi.dto.request.CreatePaymentRequest;
import com.doaibu.rebikeapi.dto.request.TransactionRequest;
import com.doaibu.rebikeapi.dto.response.*;
import com.doaibu.rebikeapi.dto.response.other.PagedResponse;
import com.doaibu.rebikeapi.entity.*;
import com.doaibu.rebikeapi.exception.CustomException;
import com.doaibu.rebikeapi.repository.*;
import com.doaibu.rebikeapi.service.MidtransService;
import com.doaibu.rebikeapi.service.NotificationService;
import com.doaibu.rebikeapi.service.TransactionService;
import com.doaibu.rebikeapi.util.GeometryUtil;
import com.doaibu.rebikeapi.util.TokenHolder;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.*;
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

    private static final int BOOKING_PAST_TOLERANCE_MINUTES = 5;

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
            throw new CustomException.BadRequestException("Only pending transactions can be cancelled.");
        }

        transaction.setBookingStatus(BookingStatus.CANCELLED);
        transaction.setPaymentStatus(PaymentStatus.CANCELLED);
        transaction.getPayment().setStatus(PaymentStatus.CANCELLED);
        transactionRepository.save(transaction);
    }

    private BigDecimal calculateTotalCost(Bike bike, LocalDateTime start, LocalDateTime end) {
        if (end.isBefore(start) || start.isEqual(end)) {
            return BigDecimal.ZERO;
        }

        long totalMinutes = Duration.between(start, end).toMinutes();
        long rentalDays;

        if (totalMinutes > 0 && totalMinutes % 1440 == 0) {
            rentalDays = totalMinutes / 1440;
        } else {
            rentalDays = (totalMinutes / 1440) + 1;
        }

        if (rentalDays == 0) {
            rentalDays = 1;
        }

        BigDecimal totalCost = BigDecimal.ZERO;

        for (int i = 0; i < rentalDays; i++) {
            LocalDateTime currentDay = start.plusDays(i);
            DayOfWeek dayOfWeek = currentDay.getDayOfWeek();

            if (dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY) {
                totalCost = totalCost.add(bike.getWeekendPricePerDay());
            } else {
                totalCost = totalCost.add(bike.getWeekdayPricePerDay());
            }
        }

        return totalCost;
    }

    @Override
    @Transactional
    public BookingResponse createBooking(TransactionRequest request) {
        try {
            if (request.getStartDate() == null || request.getEndDate() == null) {
                throw new CustomException.BadRequestException("Start date and end date are required.");
            }
            if (request.getStartDate().isBefore(LocalDateTime.now().minusMinutes(BOOKING_PAST_TOLERANCE_MINUTES))) {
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

            Point pickupPoint = GeometryUtil.createPoint(request.getPickupLatitude(), request.getPickupLongitude());

            Transaction transaction = Transaction.builder()
                    .bike(bike)
                    .customer(customer)
                    .bookingDate(LocalDateTime.now())
                    .startDate(request.getStartDate())
                    .endDate(request.getEndDate())
                    .pickupLocationPoint(pickupPoint)
                    .pickupLocationAddress(request.getPickupAddress())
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
                    .build();

            MidtransChargeResponse response = midtransService.createTransaction(payRequest);

            Payment payment = Payment.builder()
                    .orderId(orderId)
                    .amount(transaction.getTotalCost())
                    .status(PaymentStatus.PENDING)
                    .snapUrl(response.getRedirectUrl())
                    .transaction(transaction)
                    .build();

            paymentRepository.save(payment);
            return BookingResponse.builder()
                    .transactionId(transaction.getId())
                    .orderId(orderId)
                    .paymentStatus(PaymentStatus.PENDING)
                    .redirectUrl(response.getRedirectUrl())
                    .token(response.getToken())
                    .build();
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
    public PagedResponse<TransactionResponse> getTransactionHistory(Pageable pageable) {
        User customer = userRepository.findByUsername(tokenHolder.getUsername())
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("Customer not found."));

        Page<Transaction> transactionPage = transactionRepository.findByCustomer(customer, pageable);

        List<TransactionResponse> transactionResponses = transactionPage.getContent().stream()
                .map(this::mapToTransactionResponse)
                .collect(Collectors.toList());

        return PagedResponse.<TransactionResponse>builder()
                .data(transactionResponses)
                .page(transactionPage.getNumber())
                .size(transactionPage.getSize())
                .totalElements(transactionPage.getTotalElements())
                .totalPages(transactionPage.getTotalPages())
                .build();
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
    public PagedResponse<TransactionDetailResponse> getTransactionDetailsByPartnerId(String partnerId, Pageable pageable) {
        User partner = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        Page<Transaction> transactionPage = transactionRepository.findByBike_Partner(partner, pageable);

        List<TransactionDetailResponse> transactionResponses = transactionPage.getContent().stream()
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
    public PagedResponse<TransactionDetailResponse> getTransactionsForPartner(Pageable pageable, BookingStatus status) {
        User partner = userRepository.findByUsername(tokenHolder.getUsername())
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("Partner not found."));

        Page<Transaction> transactionPage = transactionRepository.findByBike_Partner(partner, pageable);

        List<TransactionDetailResponse> transactionResponses = transactionPage.getContent().stream()
                .filter(trx -> status == null || status.equals(trx.getBookingStatus()))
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
    public void updateBookingStatusByPartner(String transactionId, BookingStatus newStatus) {
        User partner = userRepository.findByUsername(tokenHolder.getUsername())
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("Partner not found."));

        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("Transaction not found."));

        if (!Objects.equals(transaction.getBike().getPartner().getId(), partner.getId())) {
            throw new CustomException.AuthorizationException("You are not authorized to modify this transaction.");
        }

        BookingStatus currentStatus = transaction.getBookingStatus();
        Bike bike = transaction.getBike();
        String title = "";
        String body = "";

        switch (newStatus) {
            case COMPLETED:
                if (currentStatus != BookingStatus.IN_PROGRESS) {
                    throw new CustomException.BadRequestException("Cannot complete a transaction that is not in progress.");
                }
                transaction.setBookingStatus(BookingStatus.COMPLETED);
                bike.setStatus(BikeStatus.AVAILABLE);
                bikeRepository.save(bike);

                title = "✅ Sewa Selesai";
                body = "Terima kasih! Transaksi sewa Anda untuk motor '" + bike.getName() + "' telah selesai.";
                break;

            case CANCELLED:
                if (currentStatus != BookingStatus.CONFIRMED && currentStatus != BookingStatus.PENDING) {
                    throw new CustomException.BadRequestException("Only confirmed or pending transactions can be cancelled by a partner.");
                }
                transaction.setBookingStatus(BookingStatus.CANCELLED);

                title = "❌ Pesanan Dibatalkan";
                body = "Mohon maaf, pesanan Anda untuk motor '" + bike.getName() + "' telah dibatalkan oleh pihak rental.";
                break;

            default:
                throw new CustomException.BadRequestException("Invalid status update. Partner can only mark as COMPLETED or CANCELLED.");
        }

        Transaction savedTransaction = transactionRepository.save(transaction);

        try {
            User customer = savedTransaction.getCustomer();
            if (customer.getFcmToken() != null && !customer.getFcmToken().isEmpty()) {
                if (!title.isEmpty()) {
                    notificationService.sendNotification(
                            customer.getFcmToken(), title, body,
                            Map.of("transactionId", savedTransaction.getId(), "screen", "TransactionDetail")
                    );
                }
            }
        } catch (Exception e) {
            System.err.println("Gagal mengirim notifikasi status update ke pelanggan: " + e.getMessage());
        }
    }

    @Override
    public FinancialSummaryResponse getFinancialSummaryForPartner() {
        User partner = userRepository.findByUsername(tokenHolder.getUsername())
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("Partner not found."));

        List<Transaction> transactions = transactionRepository.findAllByBike_Partner(partner);

        BigDecimal totalRevenue = transactions.stream()
                .filter(t -> t.getBookingStatus() == BookingStatus.COMPLETED)
                .map(Transaction::getTotalCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        int totalCompleted = (int) transactions.stream()
                .filter(t -> t.getBookingStatus() == BookingStatus.COMPLETED)
                .count();
        int totalConfirmed = (int) transactions.stream()
                .filter(t -> t.getBookingStatus() == BookingStatus.CONFIRMED)
                .count();
        int totalInProgress = (int) transactions.stream()
                .filter(t -> t.getBookingStatus() == BookingStatus.IN_PROGRESS)
                .count();
        int totalPending = (int) transactions.stream()
                .filter(t -> t.getBookingStatus() == BookingStatus.PENDING)
                .count();
        return FinancialSummaryResponse.builder()
                .totalRevenue(totalRevenue)
                .totalPendingTransactions(totalPending)
                .totalConfirmedTransactions(totalConfirmed)
                .totalInProgressTransactions(totalInProgress)
                .totalCompletedTransactions(totalCompleted)
                .build();
    }

    @Override
    public RevenueTrendResponse getRevenueTrendForPartner() {
        User partner = userRepository.findByUsername(tokenHolder.getUsername())
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("Partner not found."));

        List<Transaction> transactions = transactionRepository.findAllByBike_Partner(partner);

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
        String redirectUrl = (transaction.getPayment() != null) ? transaction.getPayment().getSnapUrl() : null;
        return TransactionResponse.builder()
                .transactionID(transaction.getId())
                .bookingDate(transaction.getBookingDate())
                .startDate(transaction.getStartDate())
                .endDate(transaction.getEndDate())
                .baseCost(transaction.getBaseCost())
                .additionalCost(transaction.getAdditionalCosts())
                .totalCost(transaction.getTotalCost())
                .paymentStatus(transaction.getPaymentStatus())
                .bookingStatus(transaction.getBookingStatus())
                .redirectUrl(redirectUrl)
                .bikePictureURL(transaction.getBike().getPhotoURL())
                .build();
    }

    private TransactionDetailResponse mapToTransactionDetailedResponse(Transaction transaction) {
        return TransactionDetailResponse.builder()
                .transactionID(transaction.getId())
                .bookingDate(transaction.getBookingDate())
                .startDate(transaction.getStartDate())
                .endDate(transaction.getEndDate())
                .baseCost(transaction.getBaseCost())
                .additionalCost(transaction.getAdditionalCosts())
                .totalCost(transaction.getTotalCost())
                .paymentStatus(transaction.getPaymentStatus())
                .bookingStatus(transaction.getBookingStatus())
                .bike(transaction.getBike() != null ? mapToBikeResponse(transaction.getBike()) : null)
                .partner(mapToPartnerDetailResponse(transaction.getBike().getPartner().getPartnerDetail()))
                .customer(mapToUserResponse(transaction.getCustomer()))
                .pickupPoint(mapToPickupPointResponse(transaction))
                .currentServerTime(LocalDateTime.now())
                .build();
    }

    private BikeResponse mapToBikeResponse(Bike bike) {
        return BikeResponse.builder()
                .bikeID(bike.getId())
                .photoURL(bike.getPhotoURL())
                .plateNumber(bike.getPlateNumber())
                .name(bike.getName())
                .brand(bike.getBrand())
                .transmissionType(bike.getTransmissionType())
                .machineCapacity(bike.getMachineCapacity())
                .weekdayPricePerDay(bike.getWeekdayPricePerDay())
                .weekendPricePerDay(bike.getWeekendPricePerDay())
                .status(bike.getStatus())
                .build();
    }

    private UserResponse mapToUserResponse(User user) {
        return UserResponse.builder()
                .userID(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .username(user.getUsername())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .photoUrl(user.getPhotoUrl())
                .isNonLocked(user.isAccountNonLocked())
                .suspensionReason(user.getSuspendReason() != null ? user.getSuspendReason() : null)
                .build();
    }

    private PartnerDetailResponse mapToPartnerDetailResponse(Partner partner) {
        return PartnerDetailResponse.builder()
                .partnerId(partner.getId())
                .firstName(partner.getUser().getFirstName())
                .lastName(partner.getUser().getLastName())
                .username(partner.getUser().getUsername())
                .email(partner.getUser().getEmail())
                .phoneNumber(partner.getUser().getPhoneNumber())
                .photoUrl(partner.getUser().getPhotoUrl())
                .isActive(partner.isActive())
                .isNonLocked(partner.getUser().isAccountNonLocked())
                .suspensionReason(partner.getUser().getSuspendReason() != null ? partner.getUser().getSuspendReason() : null)
                .location(
                        partner.getLocation() != null ?
                        PartnerDetailResponse.LocationResponse.builder()
                                .locationName(partner.getLocationName())
                                .latitude(partner.getLocation().getY())
                                .longitude(partner.getLocation().getX())
                                .build() : null
                )
                .bankName(partner.getBankName())
                .bankAccountName(partner.getBankAccountName())
                .bankAccountNumber(partner.getBankAccountNumber())
                .build();
    }

    private PickupPointResponse mapToPickupPointResponse(Transaction transaction) {
        Point locationPoint = transaction.getPickupLocationPoint();
        if (transaction.getPickupLocationPoint() == null) {
            return null;
        }
        return PickupPointResponse.builder()
                .pickupPointID(transaction.getBike().getPartner().getPartnerDetail().getId())
                .locationName(transaction.getBike().getPartner().getPartnerDetail().getLocationName())
                .address(transaction.getPickupLocationAddress())
                .latitude(locationPoint.getY())
                .longitude(locationPoint.getX())
                .build();
    }
}