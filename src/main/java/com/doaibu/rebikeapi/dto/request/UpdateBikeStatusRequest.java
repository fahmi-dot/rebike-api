package com.doaibu.rebikeapi.dto.request;

import com.doaibu.rebikeapi.constant.BikeStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateBikeStatusRequest {
    private BikeStatus status;
}