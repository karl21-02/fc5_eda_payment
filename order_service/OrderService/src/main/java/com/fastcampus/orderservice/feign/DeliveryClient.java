package com.fastcampus.orderservice.feign;

import com.fastcampus.orderservice.dto.ProcessDeliveryDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(name = "deliveryClient", url = "http://delivery-service:8080")
public interface DeliveryClient {
    @GetMapping(value = "/delivery/users/{userId}/addresses")
    Map<String, Object> getUserAddress(@PathVariable Long userId);

    @GetMapping(value = "/delivery/addresses/{addressId}")
    Map<String, Object> getAddress(@PathVariable Long addressId);

//    @PostMapping(value = "/delivery/process-delivery")
//    Map<String, Object> processDelivery(@RequestBody ProcessDeliveryDto deliveryParams);

    @GetMapping(value = "/delivery/deliveries/{deliveryId}")
    Map<String, Object> getDelivery(@PathVariable Long deliveryId);
}
