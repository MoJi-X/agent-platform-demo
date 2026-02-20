package com.agentplatform.common.model;

import lombok.Data;

import java.util.List;

@Data
public class PageResponse<T> {
    private List<T> data;
    private long total;
    private int page;
    private int size;
    private boolean hasNext;
    private boolean hasPrevious;

    public PageResponse() {}

    public PageResponse(List<T> data, long total, int page, int size) {
        this.data = data;
        this.total = total;
        this.page = page;
        this.size = size;
        this.hasNext = (page + 1) * size < total;
        this.hasPrevious = page > 0;
    }
}