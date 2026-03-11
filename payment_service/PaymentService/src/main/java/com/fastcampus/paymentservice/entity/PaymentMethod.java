package com.fastcampus.paymentservice.entity;

import com.fastcampus.paymentservice.enums.PaymentMethodType;
import jakarta.persistence.*;

@Entity
@Table(indexes = {@Index(name = "idx_userId", columnList = "userId")})
public class PaymentMethod {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    public PaymentMethodType paymentMethodType;

    public String creditCardNumber;

    public PaymentMethod() {
    }

    public PaymentMethod(Long userId, PaymentMethodType type, String creditCardNumber) {
        this.userId = userId;
        this.paymentMethodType = type;
        this.creditCardNumber = creditCardNumber;
    }

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
}