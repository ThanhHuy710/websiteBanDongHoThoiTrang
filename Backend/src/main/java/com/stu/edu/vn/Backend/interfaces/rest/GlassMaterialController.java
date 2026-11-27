package com.stu.edu.vn.Backend.interfaces.rest;

import com.stu.edu.vn.Backend.application.services.catalog.GlassMaterialService;
import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.interfaces.dto.ApiResponse;
import com.stu.edu.vn.Backend.interfaces.dto.glassmaterial.CreateGlassMaterialRequest;
import com.stu.edu.vn.Backend.interfaces.dto.glassmaterial.GlassMaterialResponse;
import com.stu.edu.vn.Backend.interfaces.dto.glassmaterial.UpdateGlassMaterialRequest;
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
        name = "Glass Materials",
        description = "CRUD operations for watch glass materials (Sapphire, Hardlex, Mineral). All responses wrapped in ApiResponse."
)
@RestController
@RequestMapping("/v1/glass-materials")
@RequiredArgsConstructor
public class GlassMaterialController {

    private final GlassMaterialService glassMaterialService;

    @Operation(summary = "Get all glass materials", description = "Returns the list of watch glass materials with pagination.")
    @GetMapping
    public ResponseEntity<ApiResponse<PageResult<GlassMaterialResponse>>> getAllGlassMaterials(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResult<GlassMaterialResponse> result = glassMaterialService.getAllGlassMaterials(page, size);
        return ResponseEntity.ok(ApiResponse.success("Retrieved all glass materials successfully.", result));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PageResult<GlassMaterialResponse>>> searchGlassMaterials(
            @RequestParam(required = false) String name,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResult<GlassMaterialResponse> result = glassMaterialService.searchGlassMaterials(name, page, size);
        return ResponseEntity.ok(ApiResponse.success("Search glass materials successfully.", result));
    }

    @Operation(summary = "Get glass material by ID", description = "Returns a single glass material by its UUID.")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<GlassMaterialResponse>> getGlassMaterialById(
            @Parameter(description = "UUID of the glass material to retrieve", required = true)
            @PathVariable String id) {
        GlassMaterialResponse response = glassMaterialService.getGlassMaterialById(id);
        return ResponseEntity.ok(ApiResponse.success("Glass material retrieved successfully.", response));
    }

    @Operation(summary = "Create a new glass material", description = "Creates a new watch glass material.")
    @PostMapping
    public ResponseEntity<ApiResponse<GlassMaterialResponse>> createGlassMaterial(
            @Valid @RequestBody CreateGlassMaterialRequest request) {
        GlassMaterialResponse response = glassMaterialService.createGlassMaterial(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Glass material created successfully.", response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<GlassMaterialResponse>> updateGlassMaterial(
            @Parameter(description = "UUID of the glass material to update", required = true)
            @PathVariable String id,
            @Valid @RequestBody UpdateGlassMaterialRequest request) {
        GlassMaterialResponse response = glassMaterialService.updateGlassMaterial(id, request);
        return ResponseEntity.ok(ApiResponse.success("Glass material updated successfully.", response));
    }

    @Operation(summary = "Delete a glass material", description = "Soft-deletes a watch glass material by UUID.")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteGlassMaterial(
            @Parameter(description = "UUID of the glass material to delete", required = true)
            @PathVariable String id) {
        glassMaterialService.deleteGlassMaterial(id);
        return ResponseEntity.ok(ApiResponse.success("Glass material deleted successfully."));
    }
}
