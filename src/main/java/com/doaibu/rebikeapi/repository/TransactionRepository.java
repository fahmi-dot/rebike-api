package com.doaibu.rebikeapi.repository;

import com.doaibu.rebikeapi.constant.BookingStatus;
import com.doaibu.rebikeapi.entity.Transaction;
import com.doaibu.rebikeapi.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, String> {
    List<Transaction> findByCustomer(User customer);

    List<Transaction> findByBike_Partner(User partner);

    @Query("SELECT SUM(t.totalCost) FROM Transaction t WHERE t.bookingStatus = :status")
    BigDecimal sumTotalCostByBookingStatus(BookingStatus status);

    List<Transaction> findAllByBookingStatusAndStartDateBetween(BookingStatus bookingStatus, LocalDateTime start, LocalDateTime end);

    List<Transaction> findAllByIsFlaggedAsPotentialFraud(boolean isFlagged);

    List<Transaction> findAllByCreatedAtAfter(LocalDateTime dateTime);
}
