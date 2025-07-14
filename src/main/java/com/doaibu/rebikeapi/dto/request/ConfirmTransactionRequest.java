package com.doaibu.rebikeapi.dto.request;

import com.doaibu.rebikeapi.constant.BookingStatus;
import lombok.Data;

@Data
public class ConfirmTransactionRequest {
    private BookingStatus status;
}