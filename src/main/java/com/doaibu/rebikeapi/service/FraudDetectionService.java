package com.doaibu.rebikeapi.service;

import com.doaibu.rebikeapi.dto.response.FlaggedTransactionResponse;
import java.util.List;

public interface FraudDetectionService {
    void detectAnomalies();
    List<FlaggedTransactionResponse> getFlaggedTransactions();
}