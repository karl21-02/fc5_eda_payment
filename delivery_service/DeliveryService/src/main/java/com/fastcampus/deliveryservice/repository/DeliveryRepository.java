package com.fastcampus.deliveryservice.repository;

import com.fastcampus.deliveryservice.entity.Delivery;
import com.fastcampus.deliveryservice.enums.DeliveryStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DeliveryRepository extends JpaRepository<Delivery, Long> {
    List<Delivery> findAllByOrderId(Long orderId);
    List<Delivery> findAllByDeliveryStatus(DeliveryStatus deliveryStatus);
}