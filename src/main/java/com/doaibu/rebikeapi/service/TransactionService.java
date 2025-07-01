package com.doaibu.rebikeapi.service;

import com.doaibu.rebikeapi.constant.BookingStatus;
import com.doaibu.rebikeapi.dto.request.TransactionRequest;
import com.doaibu.rebikeapi.dto.response.*;

import java.util.List;

public interface TransactionService {
    MidtransChargeResponse createBooking(TransactionRequest request);

    List<TransactionResponse> getTransactionHistory();

    TransactionDetailResponse getTransactionDetails(String transactionId);

    void uploadPaymentProof(String transactionId, String paymentProofUrl);

    void verifyPayment(String transactionId, boolean isValid, String reason);

    List<TransactionDetailResponse> getTransactionsForPartner();

    List<TransactionDetailResponse> getAllTransactions();

    void confirmTransaction(String transactionId, BookingStatus status);

    FinancialSummaryResponse getFinancialSummaryForPartner();

    RevenueTrendResponse getRevenueTrendForPartner();
}
