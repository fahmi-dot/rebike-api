package com.doaibu.rebikeapi.repository;

import com.doaibu.rebikeapi.constant.BookingStatus;
import com.doaibu.rebikeapi.entity.Bike;
import com.doaibu.rebikeapi.entity.Transaction;
import com.doaibu.rebikeapi.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, String> {
    Page<Transaction> findByCustomer(User customer, Pageable pageable);

    Page<Transaction> findByBike_Partner(User partner, Pageable pageable);

    List<Transaction> findAllByBike(Bike bike);

    List<Transaction> findAllByBike_Partner(User partner);

    @Query("SELECT t FROM Transaction t WHERE t.bookingStatus = com.doaibu.rebikeapi.constant.BookingStatus.CONFIRMED AND t.startDate <= :now")
    List<Transaction> findTransactionsReadyToStart(@Param("now") LocalDateTime now);

    @Query("SELECT t FROM Transaction t WHERE t.bookingStatus = com.doaibu.rebikeapi.constant.BookingStatus.IN_PROGRESS AND t.endDate <= :now")
    List<Transaction> findTransactionsReadyToEnd(@Param("now") LocalDateTime now);

    @Query("SELECT t FROM Transaction t WHERE t.bike.id = :bikeId " +
            "AND t.bookingStatus IN (com.doaibu.rebikeapi.constant.BookingStatus.CONFIRMED, com.doaibu.rebikeapi.constant.BookingStatus.IN_PROGRESS, com.doaibu.rebikeapi.constant.BookingStatus.PENDING) " +
            "AND t.startDate < :endDate AND t.endDate > :startDate")
    List<Transaction> findConflictingTransactions(
            @Param("bikeId") String bikeId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    @Query("SELECT SUM(t.totalCost) FROM Transaction t WHERE t.bookingStatus = :status")
    BigDecimal sumTotalCostByBookingStatus(BookingStatus status);

    List<Transaction> findAllByBookingStatusAndStartDateBetween(BookingStatus bookingStatus, LocalDateTime start, LocalDateTime end);

    List<Transaction> findAllByIsFlaggedAsPotentialFraud(boolean isFlagged);

    List<Transaction> findAllByCreatedAtAfter(LocalDateTime dateTime);
}
