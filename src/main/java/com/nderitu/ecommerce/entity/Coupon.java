package com.nderitu.ecommerce.entity;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "coupons")
public class Coupon extends BaseEntity { //internal coupon name & customer facing coupon code


    @Column(name = "coupon_name", nullable = false, length = 100)
    private String couponName;

    @Column(name = "coupon_code", nullable = false, length = 100)
    private String couponCode;

    @Column(name = "percentage_discount", nullable = false, precision = 5, scale = 2)
    private BigDecimal percentageDiscount;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;
}
