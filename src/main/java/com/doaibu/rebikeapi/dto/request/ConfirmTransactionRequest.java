package com.doaibu.rebikeapi.dto.request;

import com.doaibu.rebikeapi.constant.BookingStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ConfirmTransactionRequest {
    private BookingStatus status;
}