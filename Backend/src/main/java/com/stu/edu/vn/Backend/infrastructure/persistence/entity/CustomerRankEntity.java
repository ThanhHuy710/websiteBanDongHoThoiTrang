package com.stu.edu.vn.Backend.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "customer_ranks")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CustomerRankEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", length = 36, nullable = false, updatable = false)
    private String id;

    @Column(name = "name", length = 50, nullable = false)
    private String name;

    @Column(name = "min_spend", precision = 15, scale = 2, nullable = false)
    private BigDecimal minSpend = BigDecimal.ZERO;

    @Column(name = "discount_percent", precision = 5, scale = 2, nullable = false)
    private BigDecimal discountPercent = BigDecimal.ZERO;

    @Column(name = "is_free_shipping", nullable = false)
    private Boolean isFreeShipping = false;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;
}
