package com.stu.edu.vn.Backend.interfaces.dto.warranty;

import com.stu.edu.vn.Backend.domain.model.WarrantyProcessingStatus;
import com.stu.edu.vn.Backend.domain.model.WarrantyClaimType;
import com.stu.edu.vn.Backend.interfaces.dto.user.UserResponse;
import com.stu.edu.vn.Backend.interfaces.dto.branch.BranchResponse;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class WarrantyClaimResponse {

    private String id;
    private ElectronicWarrantyResponse warranty;
    private UserResponse receiverStaff;
    private WarrantyClaimType claimType;
    private boolean complimentary;
    private String policyMessage;
    private String defectDescription;
    private String attachedImages;
    private String repairSolution;
    private WarrantyProcessingStatus processingStatus;
    private LocalDateTime receiptDate;
    private String repairLocation;
    private String shippingNote;
    private String outboundTrackingCode;
    private BigDecimal estimatedCost;
    private BranchResponse branch;
}
