package com.stu.edu.vn.Backend.infrastructure.persistence.entity;

import com.stu.edu.vn.Backend.domain.model.WarrantyProcessingStatus;
import com.stu.edu.vn.Backend.domain.model.WarrantyClaimType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "warranty_receipts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WarrantyReceiptEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", length = 36, nullable = false, updatable = false)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "warranty_id", nullable = false)
    private ElectronicWarrantyEntity warranty;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receiver_staff_id")
    private UserEntity receiverStaff;

    @Enumerated(EnumType.STRING)
    @Column(name = "claim_type", length = 50, nullable = false)
    private WarrantyClaimType claimType = WarrantyClaimType.NORMAL_REPAIR;

    @Column(name = "defect_description", columnDefinition = "TEXT", nullable = false)
    private String defectDescription;

    @Column(name = "attached_images", columnDefinition = "TEXT")
    private String attachedImages;

    @Column(name = "repair_solution", columnDefinition = "TEXT")
    private String repairSolution;

    @Enumerated(EnumType.STRING)
    @Column(name = "processing_status", length = 30, nullable = false)
    private WarrantyProcessingStatus processingStatus;

    @Column(name = "receipt_date")
    private LocalDateTime receiptDate;

    @Column(name = "repair_location", length = 50, nullable = false)
    private String repairLocation = "IN_STORE";

    @Column(name = "shipping_note", columnDefinition = "TEXT")
    private String shippingNote;

    @Column(name = "outbound_tracking_code", length = 100, unique = true)
    private String outboundTrackingCode;

    @Column(name = "estimated_cost", precision = 15, scale = 2)
    private BigDecimal estimatedCost = BigDecimal.ZERO;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;
}
