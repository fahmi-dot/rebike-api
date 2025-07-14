package com.doaibu.rebikeapi.dto.request;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class PayoutRequest {
    private BigDecimal amount;
}