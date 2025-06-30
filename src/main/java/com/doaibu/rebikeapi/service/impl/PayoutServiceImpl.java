package com.doaibu.rebikeapi.service.impl;

import com.doaibu.rebikeapi.constant.BookingStatus;
import com.doaibu.rebikeapi.constant.PayoutStatus;
import com.doaibu.rebikeapi.dto.request.PayoutRequest;
import com.doaibu.rebikeapi.dto.request.ProcessPayoutRequest;
import com.doaibu.rebikeapi.dto.response.PayoutResponse;
import com.doaibu.rebikeapi.entity.Partner;
import com.doaibu.rebikeapi.entity.Payout;
import com.doaibu.rebikeapi.entity.Transaction;
import com.doaibu.rebikeapi.entity.User;
import com.doaibu.rebikeapi.repository.PayoutRepository;
import com.doaibu.rebikeapi.repository.TransactionRepository;
import com.doaibu.rebikeapi.repository.UserRepository;
import com.doaibu.rebikeapi.service.PayoutService;
import com.doaibu.rebikeapi.util.TokenHolder;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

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

    @Override
    @Transactional
    public PayoutResponse requestPayout(PayoutRequest request) {
        User partnerUser = userRepository.findByUsername(tokenHolder.getUsername())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Partner not found"));
        Partner partnerDetails = partnerUser.getPartnerDetail();

        if (partnerDetails.getBankName() == null || partnerDetails.getBankAccountNumber() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informasi bank belum lengkap. Harap lengkapi di profil Anda.");
        }

        BigDecimal totalRevenue = transactionRepository.findByBike_Partner(partnerUser).stream()
                .filter(t -> t.getBookingStatus() == BookingStatus.COMPLETED)
                .map(Transaction::getTotalCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalPaidOut = payoutRepository.findByPartnerOrderByRequestedAtDesc(partnerUser).stream()
                .filter(p -> p.getStatus() == PayoutStatus.APPROVED)
                .map(Payout::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal availableBalance = totalRevenue.subtract(totalPaidOut);

        if (request.getAmount().compareTo(availableBalance) > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Jumlah pencairan melebihi saldo yang tersedia. Saldo: Rp " + availableBalance);
        }

        if (request.getAmount().compareTo(BigDecimal.valueOf(10000)) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Jumlah pencairan minimum adalah Rp 10.000.");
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
        return mapToResponse(payout);
    }

    @Override
    @Transactional
    public void processPayout(String payoutId, ProcessPayoutRequest request) {
        Payout payout = payoutRepository.findById(payoutId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payout request not found"));

        if (payout.getStatus() != PayoutStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This payout has already been processed.");
        }

        payout.setStatus(request.getStatus());
        payout.setNotes(request.getNotes());
        payout.setProcessedAt(LocalDateTime.now());
        payoutRepository.save(payout);
    }

    @Override
    public List<PayoutResponse> getPayoutsForPartner() {
        User partnerUser = userRepository.findByUsername(tokenHolder.getUsername())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Partner not found"));
        return payoutRepository.findByPartnerOrderByRequestedAtDesc(partnerUser).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<PayoutResponse> getAllPayouts() {
        return payoutRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private PayoutResponse mapToResponse(Payout payout) {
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