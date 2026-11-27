package com.stu.edu.vn.Backend.interfaces.rest;

import com.stu.edu.vn.Backend.application.services.catalog.StyleService;
import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.interfaces.dto.ApiResponse;
import com.stu.edu.vn.Backend.interfaces.dto.style.CreateStyleRequest;
import com.stu.edu.vn.Backend.interfaces.dto.style.StyleResponse;
import com.stu.edu.vn.Backend.interfaces.dto.style.UpdateStyleRequest;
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
        name = "Styles",
        description = "CRUD operations for watch styles (Sport, Luxury, Classic). All responses wrapped in ApiResponse."
)
@RestController
@RequestMapping("/v1/styles")
@RequiredArgsConstructor
public class StyleController {

    private final StyleService styleService;

    @Operation(summary = "Get all styles", description = "Returns the list of watch styles with pagination.")
    @GetMapping
    public ResponseEntity<ApiResponse<PageResult<StyleResponse>>> getAllStyles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResult<StyleResponse> result = styleService.getAllStyles(page, size);
        return ResponseEntity.ok(ApiResponse.success("Retrieved all styles successfully.", result));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PageResult<StyleResponse>>> searchStyles(
            @RequestParam(required = false) String name,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResult<StyleResponse> result = styleService.searchStyles(name, page, size);
        return ResponseEntity.ok(ApiResponse.success("Search styles successfully.", result));
    }

    @Operation(summary = "Get style by ID", description = "Returns a single style by its UUID.")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<StyleResponse>> getStyleById(
            @Parameter(description = "UUID of the style to retrieve", required = true)
            @PathVariable String id) {
        StyleResponse response = styleService.getStyleById(id);
        return ResponseEntity.ok(ApiResponse.success("Style retrieved successfully.", response));
    }

    @Operation(summary = "Create a new style", description = "Creates a new watch style.")
    @PostMapping
    public ResponseEntity<ApiResponse<StyleResponse>> createStyle(
            @Valid @RequestBody CreateStyleRequest request) {
        StyleResponse response = styleService.createStyle(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Style created successfully.", response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<StyleResponse>> updateStyle(
            @Parameter(description = "UUID of the style to update", required = true)
            @PathVariable String id,
            @Valid @RequestBody UpdateStyleRequest request) {
        StyleResponse response = styleService.updateStyle(id, request);
        return ResponseEntity.ok(ApiResponse.success("Style updated successfully.", response));
    }

    @Operation(summary = "Delete a style", description = "Soft-deletes a watch style by UUID.")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteStyle(
            @Parameter(description = "UUID of the style to delete", required = true)
            @PathVariable String id) {
        styleService.deleteStyle(id);
        return ResponseEntity.ok(ApiResponse.success("Style deleted successfully."));
    }
}
