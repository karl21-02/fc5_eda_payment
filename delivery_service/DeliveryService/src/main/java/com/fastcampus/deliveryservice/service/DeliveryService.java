package com.fastcampus.deliveryservice.service;

import com.fastcampus.deliveryservice.dg.DeliveryAdapter;
import com.fastcampus.deliveryservice.entity.Delivery;
import com.fastcampus.deliveryservice.entity.UserAddress;
import com.fastcampus.deliveryservice.enums.DeliveryStatus;
import com.fastcampus.deliveryservice.repository.DeliveryRepository;
import com.fastcampus.deliveryservice.repository.UserAddressRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DeliveryService {

    @Autowired
    DeliveryRepository deliveryRepository;

    @Autowired
    UserAddressRepository userAddressRepository;

    @Autowired
    DeliveryAdapter deliveryAdapter;

    // 주소 등록
    public UserAddress registerAddress(Long userId, String address, String alias) {
        var userAddress = new UserAddress(userId, address, alias);
        return userAddressRepository.save(userAddress);
    }

    // 배송 요청
    public Delivery processDelivery(
            Long orderId,
            String productName,
            Long productCount,
            String address
    ) {
        var refCode = deliveryAdapter.processDelivery(productName, productCount, address);
        var delivery = new Delivery(
                orderId,
                productName,
                productCount,
                address,
                refCode,
                DeliveryStatus.REQUESTED
        );
        return deliveryRepository.save(delivery);
    }

    public Delivery getDelivery(Long deliveryId) {
        return deliveryRepository.findById(deliveryId).orElseThrow();
    }

    public UserAddress getAddress(Long addressId) {
        return userAddressRepository.findById(addressId).orElseThrow();
    }

    public List<UserAddress> getUserAddresses(Long userId) {
        return userAddressRepository.findByUserId(userId);
    }
}