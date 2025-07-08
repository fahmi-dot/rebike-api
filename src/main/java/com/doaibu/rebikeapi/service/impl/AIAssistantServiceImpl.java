package com.doaibu.rebikeapi.service.impl;

import com.doaibu.rebikeapi.constant.BookingStatus;
import com.doaibu.rebikeapi.constant.PayoutStatus;
import com.doaibu.rebikeapi.dto.request.ProcessPayoutRequest;
import com.doaibu.rebikeapi.entity.Payout;
import com.doaibu.rebikeapi.entity.Transaction;
import com.doaibu.rebikeapi.entity.User;
import com.doaibu.rebikeapi.repository.PayoutRepository;
import com.doaibu.rebikeapi.repository.SystemConfigurationRepository;
import com.doaibu.rebikeapi.repository.TransactionRepository;
import com.doaibu.rebikeapi.service.PayoutService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import com.doaibu.rebikeapi.service.AIAssistantService;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AIAssistantServiceImpl implements AIAssistantService{

    private final PayoutRepository payoutRepository;
    private final TransactionRepository transactionRepository;
    private final SystemConfigurationRepository systemConfigRepository;
    private final PayoutService payoutService;

    @Override
    @Scheduled(cron = "0 */15 * * * *")
    public void autoProcessPendingPayouts() {
        log.info("[AI Assistant] Running job: Auto Process Pending Payouts...");
        List<Payout> pendingPayouts = payoutRepository.findAllByStatus(PayoutStatus.PENDING);

        if (pendingPayouts.isEmpty()) {
            log.info("[AI Assistant] No pending payouts to process.");
            return;
        }

        log.info("[AI Assistant] Found {} pending payout(s).", pendingPayouts.size());

        for (Payout payout : pendingPayouts) {
            try {
                User partner = payout.getPartner();
                BigDecimal requestedAmount = payout.getAmount();

                BigDecimal availableBalance = calculateAvailableBalance(partner);

                if (requestedAmount.compareTo(availableBalance) <= 0) {
                    ProcessPayoutRequest processRequest = new ProcessPayoutRequest();
                    processRequest.setStatus(PayoutStatus.APPROVED);
                    processRequest.setNotes("Auto-approved by AI Assistant. Balance sufficient.");
                    payoutService.processPayout(payout.getId(), processRequest);
                    log.info("[AI Assistant] Auto-approved payout ID: {} for partner: {}", payout.getId(), partner.getUsername());
                } else {
                    ProcessPayoutRequest processRequest = new ProcessPayoutRequest();
                    processRequest.setStatus(PayoutStatus.REJECTED);
                    processRequest.setNotes("Auto-rejected by AI Assistant. Insufficient balance. Available: " + availableBalance);
                    payoutService.processPayout(payout.getId(), processRequest);
                    log.info("[AI Assistant] Auto-rejected payout ID: {} for partner: {}. Reason: Insufficient balance.", payout.getId(), partner.getUsername());
                }
            } catch (Exception e) {
                log.error("[AI Assistant] Error processing payout ID: {}. Error: {}", payout.getId(), e.getMessage());
            }
        }
    }

    private BigDecimal calculateAvailableBalance(User partner) {
        BigDecimal totalRevenue = transactionRepository.findAllByBike_Partner(partner).stream()
                .filter(t -> t.getBookingStatus() == BookingStatus.COMPLETED)
                .map(Transaction::getTotalCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal platformFeePercentage = new BigDecimal(
                systemConfigRepository.findById("platform_fee_percentage")
                        .orElseThrow(() -> new IllegalStateException("Platform fee not configured."))
                        .getConfigValue()
        );

        BigDecimal totalFee = totalRevenue.multiply(platformFeePercentage);
        BigDecimal netRevenue = totalRevenue.subtract(totalFee);

        List<Payout> partnerPayouts = payoutRepository.findByPartnerOrderByRequestedAtDesc(partner);
        BigDecimal totalPaidOutOrPending = partnerPayouts.stream()
                .filter(p -> p.getStatus() == PayoutStatus.APPROVED || p.getStatus() == PayoutStatus.PROCESSING || p.getStatus() == PayoutStatus.PENDING)
                .map(Payout::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return netRevenue.subtract(totalPaidOutOrPending);
    }
}