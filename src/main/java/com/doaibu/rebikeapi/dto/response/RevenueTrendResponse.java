package com.doaibu.rebikeapi.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class RevenueTrendResponse {
    private List<String> labels;
    private List<BigDecimal> data;
}