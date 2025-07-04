package com.doaibu.rebikeapi.service.impl;

import com.doaibu.rebikeapi.constant.BookingStatus;
import com.doaibu.rebikeapi.entity.Transaction;
import com.doaibu.rebikeapi.repository.TransactionRepository;
import com.doaibu.rebikeapi.service.NotificationService;
import com.doaibu.rebikeapi.service.ScheduledTasksService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class ScheduledTasksServiceImpl implements ScheduledTasksService {

    private final TransactionRepository transactionRepository;
    private final NotificationService notificationService;

    @Override
    @Scheduled(cron = "0 0 * * * *")
    public void sendRentalReminders() {
        log.info("Running scheduled task: sendRentalReminders");
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime reminderWindowStart = now.plusHours(1);
        LocalDateTime reminderWindowEnd = now.plusHours(2);

        List<Transaction> upcomingTransactions = transactionRepository
                .findAllByBookingStatusAndStartDateBetween(BookingStatus.CONFIRMED, reminderWindowStart, reminderWindowEnd);

        for (Transaction tx : upcomingTransactions) {
            try {
                String fcmToken = tx.getCustomer().getFcmToken();
                if (fcmToken != null && !fcmToken.isEmpty()) {
                    notificationService.sendNotification(
                            fcmToken,
                            "⏰ Pengingat Jadwal Sewa",
                            "Sewa " + tx.getBike().getName() + " Anda akan segera dimulai.",
                            Map.of("transactionId", tx.getId(), "screen", "TransactionDetail")
                    );
                    log.info("Reminder sent for transaction ID: {}", tx.getId());
                }
            } catch (Exception e) {
                log.error("Failed to send reminder for transaction ID: {}. Error: {}", tx.getId(), e.getMessage());
            }
        }
    }
}