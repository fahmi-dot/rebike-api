package com.doaibu.rebikeapi.service.impl;

import com.doaibu.rebikeapi.constant.BookingStatus;
import com.doaibu.rebikeapi.dto.request.PlatformPayoutRequest;
import com.doaibu.rebikeapi.dto.response.PlatformBalanceResponse;
import com.doaibu.rebikeapi.dto.response.PlatformPayoutResponse;
import com.doaibu.rebikeapi.entity.PlatformPayout;
import com.doaibu.rebikeapi.entity.SystemConfiguration;
import com.doaibu.rebikeapi.entity.Transaction;
import com.doaibu.rebikeapi.entity.User;
import com.doaibu.rebikeapi.exception.CustomException;
import com.doaibu.rebikeapi.repository.PlatformPayoutRepository;
import com.doaibu.rebikeapi.repository.SystemConfigurationRepository;
import com.doaibu.rebikeapi.repository.TransactionRepository;
import com.doaibu.rebikeapi.repository.UserRepository;
import com.doaibu.rebikeapi.service.PlatformFinanceService;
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
public class PlatformFinanceServiceImpl implements PlatformFinanceService {

    private final TransactionRepository transactionRepository;
    private final PlatformPayoutRepository platformPayoutRepository;
    private final SystemConfigurationRepository systemConfigRepository;
    private final UserRepository userRepository;
    private final TokenHolder tokenHolder;

    @Override
    public PlatformBalanceResponse getPlatformBalance() {
        BigDecimal platformFeePercentage = getPlatformFee();

        BigDecimal totalCompletedRevenue = transactionRepository.findAll().stream()
                .filter(t -> t.getBookingStatus() == BookingStatus.COMPLETED)
                .map(Transaction::getTotalCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalPlatformRevenue = totalCompletedRevenue.multiply(platformFeePercentage);

        BigDecimal totalWithdrawals = platformPayoutRepository.sumTotalPayouts();
        if (totalWithdrawals == null) {
            totalWithdrawals = BigDecimal.ZERO;
        }

        BigDecimal currentBalance = totalPlatformRevenue.subtract(totalWithdrawals);

        return PlatformBalanceResponse.builder()
                .totalPlatformRevenue(totalPlatformRevenue)
                .totalPlatformWithdrawals(totalWithdrawals)
                .currentBalance(currentBalance)
                .build();
    }

    @Override
    @Transactional
    public PlatformPayoutResponse performPlatformPayout(PlatformPayoutRequest request) {
        User admin = userRepository.findByUsername(tokenHolder.getUsername())
                .orElseThrow(() -> new CustomException.ResourceNotFoundException("Admin user not found"));

        PlatformBalanceResponse currentBalance = getPlatformBalance();

        if (request.getAmount().compareTo(currentBalance.getCurrentBalance()) > 0) {
            throw new CustomException.BadRequestException("Withdrawal amount exceeds platform's available balance.");
        }

        PlatformPayout payout = PlatformPayout.builder()
                .amount(request.getAmount())
                .notes(request.getNotes())
                .payoutDate(LocalDateTime.now())
                .admin(admin)
                .build();

        PlatformPayout savedPayout = platformPayoutRepository.save(payout);
        return mapToResponse(savedPayout);
    }

    @Override
    public List<PlatformPayoutResponse> getPlatformPayoutHistory() {
        return platformPayoutRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private BigDecimal getPlatformFee() {
        return new BigDecimal(
                systemConfigRepository.findById("platform_fee_percentage")
                        .orElse(new SystemConfiguration("platform_fee_percentage", "0.10")) // Default 10%
                        .getConfigValue()
        );
    }

    private PlatformPayoutResponse mapToResponse(PlatformPayout payout) {
        return PlatformPayoutResponse.builder()
                .id(payout.getId())
                .amount(payout.getAmount())
                .payoutDate(payout.getPayoutDate())
                .notes(payout.getNotes())
                .adminUsername(payout.getAdmin().getUsername())
                .build();
    }
}