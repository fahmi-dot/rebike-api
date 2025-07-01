package com.doaibu.rebikeapi.dto.response.other;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class PagedResponse<T> {
    private List<T> data;
    private int page;
    private int limit;
    private long totalElements;
    private int totalPages;
}