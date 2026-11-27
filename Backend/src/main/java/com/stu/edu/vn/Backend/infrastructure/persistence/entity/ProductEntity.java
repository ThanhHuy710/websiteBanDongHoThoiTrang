package com.stu.edu.vn.Backend.infrastructure.persistence.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.SQLRestriction;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * JPA Entity ánh xạ tới bảng {@code products} trong MySQL.
 *
 * <p>Quy tắc kiến trúc bắt buộc:</p>
 * <ul>
 *   <li>Chỉ được phép sử dụng annotation JPA/Hibernate/Lombok — TUYỆT ĐỐI không có logic nghiệp vụ.</li>
 *   <li>Khóa ngoại được ánh xạ thông qua {@code @ManyToOne} — không lưu ID thô nữa.</li>
 *   <li>{@code @OneToMany} với {@code CascadeType.ALL}: lưu Product là lưu luôn toàn bộ Variants.</li>
 *   <li>{@code @SQLRestriction}: đảm bảo collection variants chỉ chứa bản ghi chưa bị xóa mềm.
 *       Điều này cho phép dùng {@code orphanRemoval = true} mà không ảnh hưởng đến các bản ghi
 *       đã bị soft-delete (vì chúng bị lọc ra khỏi collection ngay từ đầu).</li>
 * </ul>
 */
@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", length = 36, nullable = false, updatable = false)
    private String id;

    @Column(name = "name", length = 255, nullable = false)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private CategoryEntity category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "brand_id", nullable = false)
    private BrandEntity brand;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "watch_type_id")
    private WatchTypeEntity watchType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "movement_type_id")
    private MovementTypeEntity movementType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dial_shape_id")
    private DialShapeEntity dialShape;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "style_id")
    private StyleEntity style;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "glass_material_id")
    private GlassMaterialEntity glassMaterial;


    @Column(name = "water_resistance", length = 50)
    private String waterResistance;

    @Column(name = "dial_size", length = 30)
    private String dialSize;

    @Column(name = "detailed_description", columnDefinition = "TEXT")
    private String detailedDescription;

    @Column(name = "warranty_months", nullable = false)
    private Integer warrantyMonths;


    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @SQLRestriction("deleted_at IS NULL")
    @BatchSize(size = 10)
    private List<ProductVariantEntity> variants = new ArrayList<>();

    public void addVariant(ProductVariantEntity variant) {
        variants.add(variant);
        variant.setProduct(this);
    }

    public void removeVariant(ProductVariantEntity variant) {
        variants.remove(variant);
        variant.setProduct(null);
    }
}
