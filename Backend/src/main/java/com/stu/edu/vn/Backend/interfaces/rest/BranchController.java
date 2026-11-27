package com.stu.edu.vn.Backend.interfaces.rest;

import com.stu.edu.vn.Backend.interfaces.dto.branch.NearestBranchRequest;
import com.stu.edu.vn.Backend.interfaces.dto.branch.NearestBranchResponse;

import com.stu.edu.vn.Backend.application.services.inventory.BranchService;
import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.model.Branch;
import com.stu.edu.vn.Backend.interfaces.dto.ApiResponse;
import com.stu.edu.vn.Backend.interfaces.dto.branch.BranchResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/v1/branches")
@RequiredArgsConstructor
@Tag(name = "Branches", description = "APIs for managing branches")
public class BranchController {

    private final BranchService branchService;

    @Operation(summary = "Get all branches")
    @GetMapping
    public ResponseEntity<ApiResponse<PageResult<BranchResponse>>> getAllBranches(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResult<BranchResponse> result = branchService.getAllBranches(page, size);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách chi nhánh thành công", result));
    }

    @Operation(summary = "Get nearest branch")
    @PostMapping("/nearest")
    public ResponseEntity<ApiResponse<NearestBranchResponse>> getNearestBranch(
            @Valid @RequestBody NearestBranchRequest request) {
        
        Double customerLat = request.getLatitude();
        Double customerLng = request.getLongitude();
        Integer customerDistrictId = request.getDistrictId();
        String customerWardCode = request.getWardCode();
        
        Branch nearestBranch = branchService.findNearestBranch(customerLat, customerLng, customerDistrictId, customerWardCode);
        
        // Tính lại khoảng cách để trả về
        Double distance = null;
        if (nearestBranch.getLat() != null && nearestBranch.getLng() != null) {
            double r = 6371; // Radius of the earth in km
            double dLat = Math.toRadians(nearestBranch.getLat() - customerLat);
            double dLon = Math.toRadians(nearestBranch.getLng() - customerLng);
            double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                    Math.cos(Math.toRadians(customerLat)) * Math.cos(Math.toRadians(nearestBranch.getLat())) *
                            Math.sin(dLon / 2) * Math.sin(dLon / 2);
            double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
            distance = r * c; // Distance in km
            distance = Math.round(distance * 100.0) / 100.0; // Round to 2 decimal places
        }

        NearestBranchResponse response = 
                new NearestBranchResponse(
                        nearestBranch.getId(),
                        nearestBranch.getName(),
                        nearestBranch.getDetailedAddress(),
                        distance
                );

        return ResponseEntity.ok(ApiResponse.success("Lấy chi nhánh gần nhất thành công", response));
    }
}
