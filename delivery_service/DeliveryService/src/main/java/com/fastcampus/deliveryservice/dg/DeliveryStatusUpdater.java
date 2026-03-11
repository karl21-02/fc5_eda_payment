package com.fastcampus.deliveryservice.dg;

import blackfriday.protobuf.EdaMessage;
import com.fastcampus.deliveryservice.entity.Delivery;
import com.fastcampus.deliveryservice.enums.DeliveryStatus;
import com.fastcampus.deliveryservice.repository.DeliveryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@EnableScheduling
@RequiredArgsConstructor
public class DeliveryStatusUpdater {

    private final DeliveryRepository deliveryRepository;

    @Autowired
    private KafkaTemplate<String, byte[]> kafkaTemplate;

    @Scheduled(fixedDelay = 10000)
    public void deliveryStatusUpdate() {
        System.out.println("----------- delivery status update ------------");

        var inDeliveryList = deliveryRepository.findAllByDeliveryStatus(DeliveryStatus.IN_DELIVERY);
        inDeliveryList.forEach(delivery -> {
            delivery.deliveryStatus = DeliveryStatus.COMPLETED;
            deliveryRepository.save(delivery);

            publiStatusChange(delivery);
        });

        var requestedList = deliveryRepository.findAllByDeliveryStatus(DeliveryStatus.REQUESTED);
        requestedList.forEach(delivery -> {
            delivery.deliveryStatus = DeliveryStatus.IN_DELIVERY;
            deliveryRepository.save(delivery);

            publiStatusChange(delivery);
        });
    }

    private void publiStatusChange(Delivery delivery) {
        var deliveryStatusMessage = EdaMessage.DeliveryStatusUpdateV1.newBuilder()
                .setOrderId(delivery.orderId)
                .setDeliveryId(delivery.id)
                .setDeliveryStatus(delivery.deliveryStatus.toString())
                .build();
        kafkaTemplate.send("delivery_status_update", deliveryStatusMessage.toByteArray());
    }
}
