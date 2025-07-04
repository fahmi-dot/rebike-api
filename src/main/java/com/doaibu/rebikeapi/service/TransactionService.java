package com.doaibu.rebikeapi.service;

import com.doaibu.rebikeapi.constant.BookingStatus;
import com.doaibu.rebikeapi.dto.request.CreateTransactionRequest;
import com.doaibu.rebikeapi.dto.request.TransactionRequest;
import com.doaibu.rebikeapi.dto.response.*;
import com.doaibu.rebikeapi.dto.response.other.PagedResponse;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface TransactionService {
    MidtransChargeResponse createBooking(TransactionRequest request);

    PagedResponse<TransactionDetailResponse> getAllTransactions(Pageable pageable);

    List<TransactionResponse> getTransactionHistory();

    TransactionDetailResponse getTransactionDetails(String transactionId);

    List<TransactionDetailResponse> getTransactionsForPartner();

    void verifyPayment(String transactionId, boolean isValid, String reason);

    void uploadPaymentProof(String transactionId, String paymentProofUrl);

    void confirmTransaction(String transactionId, BookingStatus status);

    FinancialSummaryResponse getFinancialSummaryForPartner();

    RevenueTrendResponse getRevenueTrendForPartner();

    TransactionDetailResponse createTransaction(CreateTransactionRequest request);
}
