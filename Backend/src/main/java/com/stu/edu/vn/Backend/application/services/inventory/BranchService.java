package com.stu.edu.vn.Backend.application.services.inventory;

import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.model.Branch;
import com.stu.edu.vn.Backend.domain.repository.BranchRepository;
import com.stu.edu.vn.Backend.interfaces.dto.branch.BranchResponse;
import com.stu.edu.vn.Backend.interfaces.mapper.BranchMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Cung cấp danh sách chi nhánh và chọn điểm xử lý giao hàng phù hợp.
@Service
@RequiredArgsConstructor
public class BranchService {

    private final BranchRepository branchRepository;
    private final BranchMapper branchMapper;
    private final BranchDeliverySelectionService branchDeliverySelectionService;

    @Transactional(readOnly = true)
    // Lấy danh sách chi nhánh theo phân trang.
    public PageResult<BranchResponse> getAllBranches(int page, int size) {
        return branchMapper.listDomainToResponse(branchRepository.findAll(page, size));
    }

    @Transactional(readOnly = true)
    // Chọn chi nhánh gần và có thời gian giao dự kiến tốt nhất.
    public Branch findNearestBranch(Double customerLat, Double customerLng, Integer customerDistrictId, String customerWardCode) {
        if (customerLat == null || customerLng == null) {
            throw new BusinessException(
                    ErrorCode.INVALID_REQUEST
            );
        }
        
        // 1. Lọc thô: Lấy top 3 chi nhánh gần nhất theo đường chim bay
        List<Branch> top3Branches = branchRepository.findTop3NearestBranches(customerLat, customerLng);
        
        if (top3Branches.isEmpty()) {
            throw new BusinessException(ErrorCode.BRANCH_NOT_FOUND);
        }
        
        return branchDeliverySelectionService
                .rankTopCandidates(top3Branches, customerDistrictId, customerWardCode)
                .get(0)
                .branch();
    }
}
