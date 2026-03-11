package com.fastcampus.deliveryservice.entity;

import jakarta.persistence.*;

@Entity
@Table(indexes = {@Index(name = "idx_userId", columnList = "userId")})
public class UserAddress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    public Long userId;

    public String address;

    public String alias;

    public UserAddress() {
    }

    public UserAddress(Long userId, String address, String alias) {
        this.userId = userId;
        this.address = address;
        this.alias = alias;
    }

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public String getAddress() { return address; }
    public String getAlias() { return alias; }
}