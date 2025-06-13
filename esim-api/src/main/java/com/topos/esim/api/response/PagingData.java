package com.topos.esim.api.response;


import com.topos.esim.api.request.PagingRequest;
import lombok.Data;

import java.util.List;

@Data
public class PagingData<T> {
    private int total;
    private int pageNo;
    private int pageSize;
    private List<T> rows;

    public PagingData() {
    }

    public PagingData(List<T> rows, int total, int pageNo, int pageSize) {
        this.total = total;
        this.pageNo = pageNo;
        this.pageSize = pageSize;
        this.rows = rows;
    }

    public PagingData(List<T> rows, int total, PagingRequest request) {
        this.total = total;
        this.pageNo = request.getPageNo();
        this.pageSize = request.getPageSize();
        this.rows = rows;
    }
}
