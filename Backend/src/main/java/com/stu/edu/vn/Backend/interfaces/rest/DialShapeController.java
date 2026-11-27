package com.stu.edu.vn.Backend.interfaces.rest;

import com.stu.edu.vn.Backend.application.services.catalog.DialShapeService;
import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.interfaces.dto.ApiResponse;
import com.stu.edu.vn.Backend.interfaces.dto.dialshape.CreateDialShapeRequest;
import com.stu.edu.vn.Backend.interfaces.dto.dialshape.DialShapeResponse;
import com.stu.edu.vn.Backend.interfaces.dto.dialshape.UpdateDialShapeRequest;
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
        name = "Dial Shapes",
        description = "CRUD operations for watch dial shapes (Round, Square, Oval). All responses wrapped in ApiResponse."
)
@RestController
@RequestMapping("/v1/dial-shapes")
@RequiredArgsConstructor
public class DialShapeController {

    private final DialShapeService dialShapeService;

    @Operation(summary = "Get all dial shapes", description = "Returns the list of watch dial shapes with pagination.")
    @GetMapping
    public ResponseEntity<ApiResponse<PageResult<DialShapeResponse>>> getAllDialShapes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResult<DialShapeResponse> result = dialShapeService.getAllDialShapes(page, size);
        return ResponseEntity.ok(ApiResponse.success("Retrieved all dial shapes successfully.", result));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PageResult<DialShapeResponse>>> searchDialShapes(
            @RequestParam(required = false) String name,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResult<DialShapeResponse> result = dialShapeService.searchDialShapes(name, page, size);
        return ResponseEntity.ok(ApiResponse.success("Search dial shapes successfully.", result));
    }

    @Operation(summary = "Get dial shape by ID", description = "Returns a single dial shape by its UUID.")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DialShapeResponse>> getDialShapeById(
            @Parameter(description = "UUID of the dial shape to retrieve", required = true)
            @PathVariable String id) {
        DialShapeResponse response = dialShapeService.getDialShapeById(id);
        return ResponseEntity.ok(ApiResponse.success("Dial shape retrieved successfully.", response));
    }

    @Operation(summary = "Create a new dial shape", description = "Creates a new watch dial shape.")
    @PostMapping
    public ResponseEntity<ApiResponse<DialShapeResponse>> createDialShape(
            @Valid @RequestBody CreateDialShapeRequest request) {
        DialShapeResponse response = dialShapeService.createDialShape(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Dial shape created successfully.", response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<DialShapeResponse>> updateDialShape(
            @Parameter(description = "UUID of the dial shape to update", required = true)
            @PathVariable String id,
            @Valid @RequestBody UpdateDialShapeRequest request) {
        DialShapeResponse response = dialShapeService.updateDialShape(id, request);
        return ResponseEntity.ok(ApiResponse.success("Dial shape updated successfully.", response));
    }

    @Operation(summary = "Delete a dial shape", description = "Soft-deletes a watch dial shape by UUID.")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteDialShape(
            @Parameter(description = "UUID of the dial shape to delete", required = true)
            @PathVariable String id) {
        dialShapeService.deleteDialShape(id);
        return ResponseEntity.ok(ApiResponse.success("Dial shape deleted successfully."));
    }
}
