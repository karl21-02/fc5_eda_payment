package com.fastcampus.deliveryservice.controller;

import com.fastcampus.deliveryservice.dto.ProcessDeliveryDto;
import com.fastcampus.deliveryservice.dto.RegisterAddressDto;
import com.fastcampus.deliveryservice.entity.Delivery;
import com.fastcampus.deliveryservice.entity.UserAddress;
import com.fastcampus.deliveryservice.service.DeliveryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class DeliveryController {

    private final DeliveryService deliveryService;

    @PostMapping("/delivery/addresses")
    public UserAddress registerAddress(@RequestBody RegisterAddressDto dto) {
        return deliveryService.registerAddress(dto.getUserId(), dto.getAddress(), dto.getAlias());
    }

//    @PostMapping("/delivery/process-delivery")
//    public Delivery processDelivery(@RequestBody ProcessDeliveryDto dto) {
//        return deliveryService.processDelivery(
//                dto.getOrderId(),
//                dto.getProductName(),
//                dto.getProductCount(),
//                dto.getAddress()
//        );
//    }

    @GetMapping("/delivery/addresses/{addressId}")
    public UserAddress getAddress(@PathVariable Long addressId) {
        return deliveryService.getAddress(addressId);
    }

    @GetMapping("/delivery/users/{userId}/addresses")
    public List<UserAddress> getUserAddresses(@PathVariable Long userId) {
        return deliveryService.getUserAddresses(userId);
    }

    @GetMapping("/delivery/deliveries/{deliveryId}")
    public Delivery getDelivery(@PathVariable Long deliveryId) {
        return deliveryService.getDelivery(deliveryId);
    }
}