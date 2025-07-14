package com.doaibu.rebikeapi.dto.request;

import com.doaibu.rebikeapi.constant.BikeStatus;
import lombok.Data;

@Data
public class UpdateBikeStatusRequest {
    private BikeStatus status;
}