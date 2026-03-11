package com.fastcampus.paymentservice.entity;

import com.fastcampus.paymentservice.enums.PaymentMethodType;
import com.fastcampus.paymentservice.enums.PaymentStatus;
import jakarta.persistence.*;

@Entity
@Table(indexes = {@Index(name="idx_userId", columnList = "userId")})
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    public Long userId;

    @Column(unique = true)
    public Long orderId; // 어떤 주문에 대한 결제, 한 주문에 대한 결제는 1번

    public Long amountKRW; // 얼마를 결제

    public PaymentMethodType paymentMethodType; // 어떤 결제 수단

    public String paymentData; // <- credit card 번호

    public PaymentStatus paymentStatus; // 결제 상태

    @Column(unique = true)
    public Long referenceCode; // 외부 시스템과 결제 연동 코드(매핑, 결제 요청시 외부 시스템에서 결제 완료후 주는 확인번호 등으로 가정)

    public Payment() {
    }

    public Payment(Long userId, Long orderId, Long amountKRW, PaymentMethodType paymentMethodType, String paymentData, PaymentStatus paymentStatus, Long referenceCode) {
        this.userId = userId;
        this.orderId = orderId;
        this.amountKRW = amountKRW;
        this.paymentMethodType = paymentMethodType;
        this.paymentData = paymentData;
        this.paymentStatus = paymentStatus;
        this.referenceCode = referenceCode;
    }
}