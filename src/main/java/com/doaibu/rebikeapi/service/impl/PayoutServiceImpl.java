package com.doaibu.rebikeapi.service.impl;

import com.doaibu.rebikeapi.constant.BookingStatus;
import com.doaibu.rebikeapi.constant.PayoutStatus;
import com.doaibu.rebikeapi.dto.request.PayoutRequest;
import com.doaibu.rebikeapi.dto.request.ProcessPayoutRequest;
import com.doaibu.rebikeapi.dto.response.PayoutResponse;
import com.doaibu.rebikeapi.dto.response.WithdrawableBalanceResponse;
import com.doaibu.rebikeapi.entity.*;
import com.doaibu.rebikeapi.exception.CustomException;
import com.doaibu.rebikeapi.repository.PayoutRepository;
import com.doaibu.rebikeapi.repository.SystemConfigurationRepository;
import com.doaibu.rebikeapi.repository.TransactionRepository;
import com.doaibu.rebikeapi.repository.UserRepository;
import com.doaibu.rebikeapi.service.PayoutService;
import com.doaibu.rebikeapi.util.TokenHolder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Value;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PayoutServiceImpl implements PayoutService {

    private final PayoutRepository payoutRepository;
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final TokenHolder tokenHolder;
    private final SystemConfigurationRepository systemConfigRepository;

    @Value("${app.payout.min-amount}")
    private BigDecimal minPayoutAmount;

    @Override
    public List<PayoutResponse> getAllPayouts() {
        return payoutRepository.findAll().stream()
                .map(this::mapToPayoutResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<PayoutResponse> getPayoutsForPartner() {
        User partnerUser = userRepository.findByUsername(tokenHolder.getUsername())
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("Partner not found."));
        return payoutRepository.findByPartnerOrderByRequestedAtDesc(partnerUser).stream()
                .map(this::mapToPayoutResponse)
                .collect(Collectors.toList());
    }

    @Override
    public WithdrawableBalanceResponse getWithdrawableBalance() {
        User partnerUser = userRepository.findByUsername(tokenHolder.getUsername())
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("Partner not found."));

        // 1. Hitung total pendapatan dari transaksi yang selesai
        BigDecimal totalRevenue = transactionRepository.findAllByBike_Partner(partnerUser).stream()
                .filter(t -> t.getBookingStatus() == BookingStatus.COMPLETED)
                .map(Transaction::getTotalCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 2. Ambil persentase biaya platform
        BigDecimal platformFeePercentage = new BigDecimal(
                systemConfigRepository.findById("platform_fee_percentage")
                        .orElse(new SystemConfiguration("platform_fee_percentage", "0.10")) // Default 10% jika tidak ada
                        .getConfigValue()
        );

        // 3. Hitung pendapatan bersih
        BigDecimal totalFee = totalRevenue.multiply(platformFeePercentage);
        BigDecimal netRevenue = totalRevenue.subtract(totalFee);

        // 4. Hitung total yang sudah ditarik atau sedang diproses
        List<Payout> partnerPayouts = payoutRepository.findByPartnerOrderByRequestedAtDesc(partnerUser);
        BigDecimal totalPaidOut = partnerPayouts.stream()
                .filter(p -> p.getStatus() == PayoutStatus.APPROVED)
                .map(Payout::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalPendingOrProcessing = partnerPayouts.stream()
                .filter(p -> p.getStatus() == PayoutStatus.PENDING || p.getStatus() == PayoutStatus.PROCESSING)
                .map(Payout::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 5. Hitung saldo yang bisa ditarik
        BigDecimal availableBalance = netRevenue.subtract(totalPaidOut).subtract(totalPendingOrProcessing);

        return WithdrawableBalanceResponse.builder()
                .totalRevenue(totalRevenue)
                .platformFee(totalFee)
                .netRevenue(netRevenue)
                .totalWithdrawn(totalPaidOut)
                .pendingWithdrawal(totalPendingOrProcessing)
                .withdrawableAmount(availableBalance)
                .build();
    }

    @Override
    @Transactional
    public PayoutResponse requestPayout(PayoutRequest request) {
        User partnerUser = userRepository.findByUsername(tokenHolder.getUsername())
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("Partner not found."));

        Partner partnerDetails = partnerUser.getPartnerDetail();
        if (partnerDetails == null || !partnerDetails.isVerified()) {
            throw new CustomException.AuthorizationException("Your partner account must be verified to request a payout.");
        }
        if (partnerDetails.getBankName() == null || partnerDetails.getBankAccountNumber() == null) {
            throw new CustomException.BadRequestException("Bank information is incomplete. Please complete it in your profile.");
        }

        WithdrawableBalanceResponse balance = getWithdrawableBalance();

        if (request.getAmount().compareTo(balance.getWithdrawableAmount()) > 0) {
            throw new CustomException.BadRequestException("The withdrawal amount exceeds the available balance. Balance is IDR " + balance.getWithdrawableAmount());
        }

        if (request.getAmount().compareTo(minPayoutAmount) < 0) {
            throw new CustomException.BadRequestException("The minimum withdrawal amount is IDR " + minPayoutAmount);
        }

        Payout payout = Payout.builder()
                .partner(partnerUser)
                .amount(request.getAmount())
                .status(PayoutStatus.PENDING)
                .requestedAt(LocalDateTime.now())
                .build();
        payoutRepository.save(payout);
        return mapToPayoutResponse(payout);
    }

    @Override
    @Transactional
    public void processPayout(String payoutId, ProcessPayoutRequest request) {
        Payout payout = payoutRepository.findById(payoutId)
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("Payout request not found."));
        if (payout.getStatus() != PayoutStatus.PENDING) {
            throw new CustomException.BadRequestException("This payout has already been processed.");
        }

        if (request.getStatus() == PayoutStatus.APPROVED) {
            payout.setStatus(PayoutStatus.APPROVED);
            payout.setNotes(request.getNotes() != null ? request.getNotes() : "Approved manually by admin.");
        } else if (request.getStatus() == PayoutStatus.REJECTED) {
            payout.setStatus(PayoutStatus.REJECTED);
            payout.setNotes(request.getNotes());
        } else {
            payout.setStatus(request.getStatus());
            payout.setNotes(request.getNotes());
        }


        payout.setProcessedAt(LocalDateTime.now());
        payoutRepository.save(payout);
    }

    private PayoutResponse mapToPayoutResponse(Payout payout) {
        return PayoutResponse.builder()
                .id(payout.getId())
                .partnerName(payout.getPartner().getFirstName())
                .amount(payout.getAmount())
                .status(payout.getStatus())
                .requestedAt(payout.getRequestedAt())
                .processedAt(payout.getProcessedAt())
                .notes(payout.getNotes())
                .build();
    }
}