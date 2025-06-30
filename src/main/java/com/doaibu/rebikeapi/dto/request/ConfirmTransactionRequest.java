package com.doaibu.rebikeapi.dto.request;

import com.doaibu.rebikeapi.constant.BookingStatus;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ConfirmTransactionRequest {
    private BookingStatus status;
}