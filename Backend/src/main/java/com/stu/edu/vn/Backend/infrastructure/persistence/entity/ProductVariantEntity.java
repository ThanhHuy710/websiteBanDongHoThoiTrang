package com.stu.edu.vn.Backend.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "product_variants")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductVariantEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", length = 36, nullable = false, updatable = false)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private ProductEntity product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "strap_material_id")
    private StrapMaterialEntity strapMaterial;


    @Column(name = "sku", length = 50, nullable = false, unique = true)
    private String sku;

    @Column(name = "color_scheme", length = 150, nullable = false)
    private String colorScheme;

    @Column(name = "listed_price", nullable = false, precision = 15, scale = 2)
    private BigDecimal listedPrice;

    @Column(name = "image_url", length = 255)
    private String imageUrl;



    @Column(name = "low_stock_threshold")
    private Integer lowStockThreshold;

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;


    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;
}
