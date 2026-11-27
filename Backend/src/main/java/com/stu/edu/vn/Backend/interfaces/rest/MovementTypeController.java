package com.stu.edu.vn.Backend.interfaces.rest;

import com.stu.edu.vn.Backend.application.services.catalog.MovementTypeService;
import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.interfaces.dto.ApiResponse;
import com.stu.edu.vn.Backend.interfaces.dto.movementtype.CreateMovementTypeRequest;
import com.stu.edu.vn.Backend.interfaces.dto.movementtype.MovementTypeResponse;
import com.stu.edu.vn.Backend.interfaces.dto.movementtype.UpdateMovementTypeRequest;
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
        name = "Movement Types",
        description = "CRUD operations for watch movement types (Automatic, Quartz, Eco-Drive). All responses wrapped in ApiResponse."
)
@RestController
@RequestMapping("/v1/movement-types")
@RequiredArgsConstructor
public class MovementTypeController {

    private final MovementTypeService movementTypeService;

    @Operation(summary = "Get all movement types", description = "Returns the list of watch movement types with pagination.")
    @GetMapping
    public ResponseEntity<ApiResponse<PageResult<MovementTypeResponse>>> getAllMovementTypes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResult<MovementTypeResponse> result = movementTypeService.getAllMovementTypes(page, size);
        return ResponseEntity.ok(ApiResponse.success("Retrieved all movement types successfully.", result));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PageResult<MovementTypeResponse>>> searchMovementTypes(
            @RequestParam(required = false) String name,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResult<MovementTypeResponse> result = movementTypeService.searchMovementTypes(name, page, size);
        return ResponseEntity.ok(ApiResponse.success("Search movement types successfully.", result));
    }

    @Operation(summary = "Get movement type by ID", description = "Returns a single movement type by its UUID.")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<MovementTypeResponse>> getMovementTypeById(
            @Parameter(description = "UUID of the movement type to retrieve", required = true)
            @PathVariable String id) {
        MovementTypeResponse response = movementTypeService.getMovementTypeById(id);
        return ResponseEntity.ok(ApiResponse.success("Movement type retrieved successfully.", response));
    }

    @Operation(summary = "Create a new movement type", description = "Creates a new watch movement type.")
    @PostMapping
    public ResponseEntity<ApiResponse<MovementTypeResponse>> createMovementType(
            @Valid @RequestBody CreateMovementTypeRequest request) {
        MovementTypeResponse response = movementTypeService.createMovementType(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Movement type created successfully.", response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<MovementTypeResponse>> updateMovementType(
            @Parameter(description = "UUID of the movement type to update", required = true)
            @PathVariable String id,
            @Valid @RequestBody UpdateMovementTypeRequest request) {
        MovementTypeResponse response = movementTypeService.updateMovementType(id, request);
        return ResponseEntity.ok(ApiResponse.success("Movement type updated successfully.", response));
    }

    @Operation(summary = "Delete a movement type", description = "Soft-deletes a watch movement type by UUID.")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteMovementType(
            @Parameter(description = "UUID of the movement type to delete", required = true)
            @PathVariable String id) {
        movementTypeService.deleteMovementType(id);
        return ResponseEntity.ok(ApiResponse.success("Movement type deleted successfully."));
    }
}
