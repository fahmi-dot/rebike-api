package com.doaibu.rebikeapi.service.impl;

import com.doaibu.rebikeapi.dto.response.FlaggedTransactionResponse;
import com.doaibu.rebikeapi.entity.Transaction;
import com.doaibu.rebikeapi.repository.TransactionRepository;
import com.doaibu.rebikeapi.service.FraudDetectionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class FraudDetectionServiceImpl implements FraudDetectionService {

    private final TransactionRepository transactionRepository;
    private static final int RENTAL_FREQUENCY_THRESHOLD = 3;
    private static final int RENTAL_FREQUENCY_HOURS = 24;

    @Override
    @Scheduled(cron = "0 0 */1 * * *")
    public void detectAnomalies() {
        log.info("[AI Assistant] Running job: Fraud Detection...");

        LocalDateTime thresholdTime = LocalDateTime.now().minusHours(RENTAL_FREQUENCY_HOURS);

        List<Transaction> recentTransactions = transactionRepository.findAllByCreatedAtAfter(thresholdTime);

        Map<String, List<Transaction>> transactionsByUser = recentTransactions.stream()
                .collect(Collectors.groupingBy(tx -> tx.getCustomer().getId()));

        for (Map.Entry<String, List<Transaction>> entry : transactionsByUser.entrySet()) {
            if (entry.getValue().size() > RENTAL_FREQUENCY_THRESHOLD) {
                log.warn("[AI Assistant] Potential fraud detected for user ID: {}. Found {} rentals in the last {} hours.",
                        entry.getKey(), entry.getValue().size(), RENTAL_FREQUENCY_HOURS);

                for (Transaction tx : entry.getValue()) {
                    tx.setFlaggedAsPotentialFraud(true);
                    tx.setFraudFlagReason("Frequent rentals (" + entry.getValue().size() + "x in " + RENTAL_FREQUENCY_HOURS + "h) by user.");
                    transactionRepository.save(tx);
                }
            }
        }

        log.info("[AI Assistant] Fraud Detection job finished.");
    }

    @Override
    public List<FlaggedTransactionResponse> getFlaggedTransactions() {
        return transactionRepository.findAllByIsFlaggedAsPotentialFraud(true).stream()
                .map(tx -> FlaggedTransactionResponse.builder()
                        .transactionId(tx.getId())
                        .customerName(tx.getCustomer().getFirstName() + " " + tx.getCustomer().getLastName())
                        .bikeName(tx.getBike().getName())
                        .transactionDate(tx.getCreatedAt())
                        .totalCost(tx.getTotalCost())
                        .reason(tx.getFraudFlagReason())
                        .build())
                .collect(Collectors.toList());
    }
}