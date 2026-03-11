package com.fastcampus.paymentservice.service;

import com.fastcampus.paymentservice.entity.Payment;
import com.fastcampus.paymentservice.entity.PaymentMethod;
import com.fastcampus.paymentservice.enums.PaymentMethodType;
import com.fastcampus.paymentservice.enums.PaymentStatus;
import com.fastcampus.paymentservice.pg.CreditCardPaymentAdapter;
import com.fastcampus.paymentservice.repository.PaymentMethodRepository;
import com.fastcampus.paymentservice.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PaymentService {

    @Autowired
    PaymentRepository paymentRepository;

    @Autowired
    PaymentMethodRepository paymentMethodRepository;

    @Autowired
    CreditCardPaymentAdapter creditCardPaymentAdapter;

    // 결제 방법 등록
    public PaymentMethod registerPaymentMethod(
            Long userId,
            PaymentMethodType paymentMethodType,
            String creditCardNumber
    ) {
        var paymentMethod = new PaymentMethod(userId, paymentMethodType, creditCardNumber);
        return paymentMethodRepository.save(paymentMethod);
    }

    // 결제 진행
    public Payment processPayment(
            Long userId,
            Long orderId,
            Long amountKRW,
            Long paymentMethodId
    ) {
        var paymentMethod = paymentMethodRepository.findById(paymentMethodId).orElseThrow();

        if(paymentMethod.paymentMethodType != PaymentMethodType.CREDIT_CARD) {
            throw new IllegalArgumentException("Unsupported payment method type");
        }

        // 실제 결제 진행
        // adapter 패턴
        // 세부적인 구현 사항을 바꾸더라고 사용은 동일한 방식으로 사용 가능한 패턴
        var refCode = creditCardPaymentAdapter.processCreditCardPayment(amountKRW, paymentMethod.creditCardNumber);

        var payment = new Payment(
                userId,
                orderId,
                amountKRW,
                paymentMethod.paymentMethodType,
                paymentMethod.creditCardNumber,
                PaymentStatus.COMPLETED,
                refCode
        );

        return paymentRepository.save(payment);
    }

    // 유저의 결제 수단 조회
    public PaymentMethod getPaymentMethodByUser(Long userId) {
        return paymentMethodRepository.findByUserId(userId).stream().findFirst().orElseThrow();
    }

    // 결제 완료에 대한 상세 정보
    public Payment getPayment(Long paymentId) {
        return paymentRepository.findById(paymentId).orElseThrow();
    }
}