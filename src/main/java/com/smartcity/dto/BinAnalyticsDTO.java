package com.smartcity.dto;

public class BinAnalyticsDTO {

    private long full;
    private long partial;
    private long empty;

    public BinAnalyticsDTO(long full, long partial, long empty) {
        this.full = full;
        this.partial = partial;
        this.empty = empty;
    }

    public long getFull() {
        return full;
    }

    public long getPartial() {
        return partial;
    }

    public long getEmpty() {
        return empty;
    }
}