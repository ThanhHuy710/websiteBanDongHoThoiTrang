package com.stu.edu.vn.Backend.interfaces.rest;

import com.stu.edu.vn.Backend.application.services.catalog.StrapMaterialService;
import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.interfaces.dto.ApiResponse;
import com.stu.edu.vn.Backend.interfaces.dto.strapmaterial.CreateStrapMaterialRequest;
import com.stu.edu.vn.Backend.interfaces.dto.strapmaterial.StrapMaterialResponse;
import com.stu.edu.vn.Backend.interfaces.dto.strapmaterial.UpdateStrapMaterialRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(
        name = "Strap Materials",
        description = "CRUD operations for watch strap materials (Leather, Stainless Steel, Rubber, Fabric). All responses wrapped in ApiResponse."
)
@RestController
@RequestMapping("/v1/strap-materials")
@RequiredArgsConstructor
public class StrapMaterialController {

    private final StrapMaterialService strapMaterialService;

    @Operation(summary = "Get all strap materials", description = "Returns the list of watch strap materials with pagination.")
    @GetMapping
    public ResponseEntity<ApiResponse<PageResult<StrapMaterialResponse>>> getAllStrapMaterials(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResult<StrapMaterialResponse> result = strapMaterialService.getAllStrapMaterials(page, size);
        return ResponseEntity.ok(ApiResponse.success("Retrieved all strap materials successfully.", result));
    }

    @Operation(summary = "Get strap material by ID", description = "Returns a single strap material by its UUID.")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<StrapMaterialResponse>> getStrapMaterialById(
            @Parameter(description = "UUID of the strap material to retrieve", required = true)
            @PathVariable String id) {
        StrapMaterialResponse response = strapMaterialService.getStrapMaterialById(id);
        return ResponseEntity.ok(ApiResponse.success("Strap material retrieved successfully.", response));
    }

    @Operation(summary = "Create a new strap material", description = "Creates a new watch strap material.")
    @PostMapping
    public ResponseEntity<ApiResponse<StrapMaterialResponse>> createStrapMaterial(
            @Valid @RequestBody CreateStrapMaterialRequest request) {
        StrapMaterialResponse response = strapMaterialService.createStrapMaterial(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Strap material created successfully.", response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<StrapMaterialResponse>> updateStrapMaterial(
            @Parameter(description = "UUID of the strap material to update", required = true)
            @PathVariable String id,
            @Valid @RequestBody UpdateStrapMaterialRequest request) {
        StrapMaterialResponse response = strapMaterialService.updateStrapMaterial(id, request);
        return ResponseEntity.ok(ApiResponse.success("Strap material updated successfully.", response));
    }

    @Operation(summary = "Delete a strap material", description = "Soft-deletes a watch strap material by UUID.")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteStrapMaterial(
            @Parameter(description = "UUID of the strap material to delete", required = true)
            @PathVariable String id) {
        strapMaterialService.deleteStrapMaterial(id);
        return ResponseEntity.ok(ApiResponse.success("Strap material deleted successfully."));
    }
}
