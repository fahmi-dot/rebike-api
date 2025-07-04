package com.doaibu.rebikeapi.dto.request;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CreateTransactionRequest {

    private String bikeId;

    private LocalDateTime startDate;

    private int durationInDays;

}