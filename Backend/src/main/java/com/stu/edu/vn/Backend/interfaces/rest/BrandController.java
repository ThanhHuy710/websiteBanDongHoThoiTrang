package com.stu.edu.vn.Backend.interfaces.rest;

import com.stu.edu.vn.Backend.application.services.catalog.BrandService;
import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.interfaces.dto.ApiResponse;
import com.stu.edu.vn.Backend.interfaces.dto.brand.CreateBrandRequest;
import com.stu.edu.vn.Backend.interfaces.dto.brand.BrandResponse;
import com.stu.edu.vn.Backend.interfaces.dto.brand.UpdateBrandRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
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
        name = "Brands",
        description = "CRUD operations for watch brands. All responses are wrapped in a uniform ApiResponse<T> envelope."
)
@RestController
@RequestMapping("/v1/brands")
@RequiredArgsConstructor
public class BrandController {

    private final BrandService brandService;

    @Operation(
            summary = "Get all brands",
            description = "Returns the list of watch brands stored in the system with pagination."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Brands retrieved successfully",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ApiResponse.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "success": true,
                                      "message": "Retrieved all brands successfully.",
                                      "data": {
                                        "data": [
                                          { "id": "1", "name": "Tissot", "slug": "tissot", "originId": "100", "originName": "Thụy Sỹ" }
                                        ],
                                        "currentPage": 0,
                                        "totalPages": 1,
                                        "totalElements": 1
                                      }
                                    }""")
                    )
            )
    })
    @GetMapping
    public ResponseEntity<ApiResponse<PageResult<BrandResponse>>> getAllBrands(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResult<BrandResponse> result = brandService.getAllBrands(page, size);
        return ResponseEntity.ok(ApiResponse.success("Retrieved all brands successfully.", result));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PageResult<BrandResponse>>> searchBrands(
            @RequestParam(required = false) String name,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResult<BrandResponse> result = brandService.searchBrands(name, page, size);
        return ResponseEntity.ok(ApiResponse.success("Search brands successfully.", result));
    }

    @Operation(
            summary = "Get brand by ID",
            description = "Returns a single brand identified by its UUID."
    )
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BrandResponse>> getBrandById(
            @Parameter(description = "UUID of the brand to retrieve", required = true)
            @PathVariable String id) {
        BrandResponse response = brandService.getBrandById(id);
        return ResponseEntity.ok(ApiResponse.success("Brand retrieved successfully.", response));
    }

    @Operation(
            summary = "Create a new brand",
            description = "Persists a new watch brand."
    )
    @PostMapping
    public ResponseEntity<ApiResponse<BrandResponse>> createBrand(
            @Valid @RequestBody CreateBrandRequest request) {
        BrandResponse response = brandService.createBrand(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Brand created successfully.", response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<BrandResponse>> updateBrand(
            @Parameter(description = "UUID of the brand to update", required = true)
            @PathVariable String id,
            @Valid @RequestBody UpdateBrandRequest request) {
        BrandResponse response = brandService.updateBrand(id, request);
        return ResponseEntity.ok(ApiResponse.success("Brand updated successfully.", response));
    }

    @Operation(
            summary = "Delete a brand",
            description = "Soft-deletes a brand by its UUID."
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteBrand(
            @Parameter(description = "UUID of the brand to delete", required = true)
            @PathVariable String id) {
        brandService.deleteBrand(id);
        return ResponseEntity.ok(ApiResponse.success("Brand deleted successfully."));
    }
}
