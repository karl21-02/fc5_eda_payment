package com.fastcampus.deliveryservice.dg;

import org.springframework.stereotype.Component;

@Component
public class FastDeliveryAdapter implements DeliveryAdapter {

    @Override
    public Long processDelivery(String productName, Long productCount, String address) {
        // delivery proccess

        return 111111111L;
    }
}
