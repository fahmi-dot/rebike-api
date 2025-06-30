package com.doaibu.rebikeapi.dto.request;

import com.doaibu.rebikeapi.constant.BikeStatus;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateBikeStatusRequest {
    private BikeStatus status;
}