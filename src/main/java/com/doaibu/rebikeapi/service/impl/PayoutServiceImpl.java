package com.doaibu.rebikeapi.service.impl;

import com.doaibu.rebikeapi.constant.BookingStatus;
import com.doaibu.rebikeapi.service.impl.DuitkuServiceImpl;
import com.doaibu.rebikeapi.constant.PayoutStatus;
import com.doaibu.rebikeapi.dto.request.PayoutRequest;
import com.doaibu.rebikeapi.dto.request.ProcessPayoutRequest;
import com.doaibu.rebikeapi.dto.response.PayoutResponse;
import com.doaibu.rebikeapi.entity.Partner;
import com.doaibu.rebikeapi.entity.Payout;
import com.doaibu.rebikeapi.entity.Transaction;
import com.doaibu.rebikeapi.entity.User;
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
    private final DuitkuServiceImpl duitkuService;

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
    @Transactional
    public PayoutResponse requestPayout(PayoutRequest request) {
        User partnerUser = userRepository.findByUsername(tokenHolder.getUsername())
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("Partner not found."));
        Partner partnerDetails = partnerUser.getPartnerDetail();

        if (partnerDetails.getBankName() == null || partnerDetails.getBankAccountNumber() == null) {
            throw new CustomException.BadRequestException("Bank information is incomplete. Please complete it in your profile.");
        }

        BigDecimal platformFeePercentage = new BigDecimal(
                systemConfigRepository.findById("platform_fee_percentage")
                        .orElseThrow(() -> new IllegalStateException("Platform fee not configured."))
                        .getConfigValue()
        );

        BigDecimal totalRevenue = transactionRepository.findByBike_Partner(partnerUser).stream()
                .filter(t -> t.getBookingStatus() == BookingStatus.COMPLETED)
                .map(Transaction::getTotalCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalFee = totalRevenue.multiply(platformFeePercentage);
        BigDecimal netRevenue = totalRevenue.subtract(totalFee);

        BigDecimal totalPaidOut = payoutRepository.findByPartnerOrderByRequestedAtDesc(partnerUser).stream()
                .filter(p -> p.getStatus() == PayoutStatus.APPROVED)
                .map(Payout::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal availableBalance = netRevenue.subtract(totalPaidOut);

        if (request.getAmount().compareTo(availableBalance) > 0) {
            throw new CustomException.BadRequestException("The withdrawal amount exceeds the available balance. Balance is IDR " + availableBalance);
        }

        if (request.getAmount().compareTo(BigDecimal.valueOf(10000)) < 0) {
            throw new CustomException.BadRequestException("The minimum withdrawal amount is IDR 10.000");
        }

        String bankDetails = String.format("%s - %s a/n %s",
                partnerDetails.getBankName(),
                partnerDetails.getBankAccountNumber(),
                partnerDetails.getBankAccountName());

        Payout payout = Payout.builder()
                .partner(partnerUser)
                .amount(request.getAmount())
                .status(PayoutStatus.PENDING)
                .requestedAt(LocalDateTime.now())
                .bankDetailsSnapshot(bankDetails)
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
            try {
                duitkuService.createPayout(
                        payout.getPartner(),
                        payout.getAmount(),
                        "PAYOUT-" + payout.getId()
                );
                // Ubah status menjadi PROCESSING, status final akan diupdate oleh callback
                payout.setStatus(PayoutStatus.PROCESSING);
                payout.setNotes("Approved and sent to Duitku for processing.");
            } catch (Exception e) {
                payout.setStatus(PayoutStatus.REJECTED);
                payout.setNotes("Failed to process disbursement: " + e.getMessage());
                payoutRepository.save(payout);
                throw new CustomException.PaymentException("Duitku disbursement failed: " + e.getMessage());
            }
        } else {
            payout.setStatus(PayoutStatus.REJECTED);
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
                .bankDetailsSnapshot(payout.getBankDetailsSnapshot())
                .notes(payout.getNotes())
                .build();
    }
}