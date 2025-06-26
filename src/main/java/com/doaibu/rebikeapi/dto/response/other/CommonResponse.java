package com.doaibu.rebikeapi.dto.response.other;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CommonResponse<T> {
    private String message;
    private int statusCode;
    private T data;
}
