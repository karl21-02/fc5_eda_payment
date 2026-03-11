package com.fastcampus.catalogservice.mysql.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
public class SellerProduct {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id; // productId로 사용

    public Long sellerId;

    public SellerProduct(Long sellerId) {
        this.sellerId = sellerId;
    }

    public SellerProduct() {

    }
}