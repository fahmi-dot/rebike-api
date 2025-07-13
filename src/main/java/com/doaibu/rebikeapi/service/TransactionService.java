package com.doaibu.rebikeapi.service;

import com.doaibu.rebikeapi.constant.BookingStatus;
import com.doaibu.rebikeapi.dto.request.TransactionRequest;
import com.doaibu.rebikeapi.dto.response.*;
import com.doaibu.rebikeapi.dto.response.other.PagedResponse;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface TransactionService {
    BookingResponse createBooking(TransactionRequest request);

    PagedResponse<TransactionDetailResponse> getAllTransactions(Pageable pageable);

    PagedResponse<TransactionResponse> getTransactionHistory(Pageable pageable);

    TransactionDetailResponse getTransactionDetails(String transactionId);

    PagedResponse<TransactionDetailResponse> getTransactionDetailsByPartnerId(String partnerId, Pageable pageable);

    PagedResponse<TransactionDetailResponse> getTransactionsForPartner(Pageable pageable, BookingStatus status);

    void verifyPayment(String transactionId, boolean isValid, String reason);

    void processSuccessfulPayment(String transactionId);

    void processFailedOrCancelledPayment(String transactionId);

    void updateBookingStatusByPartner(String transactionId, BookingStatus status);

    FinancialSummaryResponse getFinancialSummaryForPartner();

    RevenueTrendResponse getRevenueTrendForPartner();

}