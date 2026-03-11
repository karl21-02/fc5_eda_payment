package com.fastcampus.paymentservice.controller;

import com.fastcampus.paymentservice.dto.PaymentMethodDto;
import com.fastcampus.paymentservice.dto.ProcessPaymentDto;
import com.fastcampus.paymentservice.entity.Payment;
import com.fastcampus.paymentservice.entity.PaymentMethod;
import com.fastcampus.paymentservice.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
public class PaymentController {

    @Autowired
    PaymentService paymentService;

    @PostMapping("/payment/methods")
    public PaymentMethod registerPaymentMethod(@RequestBody PaymentMethodDto dto) {
        return paymentService.registerPaymentMethod(dto.getUserId(), dto.getPaymentMethodType(), dto.getCreditCardNumber());
    }

//    @PostMapping("/payment/process-payment")
//    public Payment processPayment(@RequestBody ProcessPaymentDto dto) {
//        return paymentService.processPayment(dto.getUserId(), dto.getOrderId(), dto.getAmountKRW(), dto.getPaymentMethodId());
//    }

    @GetMapping("/payment/users/{userId}/first-method")
    public PaymentMethod getPaymentMethod(@PathVariable Long userId) {
        return paymentService.getPaymentMethodByUser(userId);
    }

    @GetMapping("/payment/payments/{paymentId}")
    public Payment getPayment(@PathVariable Long paymentId) {
        return paymentService.getPayment(paymentId);
    }
}