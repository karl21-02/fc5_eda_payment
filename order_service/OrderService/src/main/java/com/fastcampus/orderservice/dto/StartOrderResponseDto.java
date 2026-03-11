package com.fastcampus.orderservice.dto;

import java.util.Map;

public class StartOrderResponseDto {
    public Long orderId;
    public Map<String, Object> paymentMethod;
    public Map<String, Object> address;

    public StartOrderResponseDto() {
    }

    public StartOrderResponseDto(Long orderId) {
        this.orderId = orderId;
    }
}