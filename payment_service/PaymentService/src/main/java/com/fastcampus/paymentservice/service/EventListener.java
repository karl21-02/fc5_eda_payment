package com.fastcampus.paymentservice.service;

import blackfriday.protobuf.EdaMessage;
import com.google.protobuf.InvalidProtocolBufferException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class EventListener {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    PaymentService paymentService;

    @Autowired
    private KafkaTemplate<String, byte[]> kafkaTemplate;

    @KafkaListener(topics = "payment_request")
    public void consumePaymentRequest(byte[] message) throws InvalidProtocolBufferException {
        var object = EdaMessage.PaymentRequestV1.parseFrom(message);

        logger.info("[payment_request] consumed: {}", object);

        var payment = paymentService.processPayment(
                object.getUserId(),
                object.getOrderId(),
                object.getAmountKRW(),
                object.getPaymentMethodId()
        );

        var paymentResultMessage = EdaMessage.PaymentResultV1.newBuilder()
                        .setOrderId(payment.orderId)
                        .setPaymentId(payment.id)
                        .setPaymentStatus(payment.paymentStatus.toString())
                        .build();

        kafkaTemplate.send("payment_result", paymentResultMessage.toByteArray());

        logger.info("[payment_result] published: orderId={}, paymentId={}", payment.orderId, payment.id);
    }
}