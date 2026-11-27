package com.stu.edu.vn.Backend.interfaces.rest;

import com.stu.edu.vn.Backend.application.services.catalog.WatchTypeService;
import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.interfaces.dto.ApiResponse;
import com.stu.edu.vn.Backend.interfaces.dto.watchtype.CreateWatchTypeRequest;
import com.stu.edu.vn.Backend.interfaces.dto.watchtype.WatchTypeResponse;
import com.stu.edu.vn.Backend.interfaces.dto.watchtype.UpdateWatchTypeRequest;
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
        name = "Watch Types",
        description = "CRUD operations for watch types (gender categories: Men, Women, Couple). All responses are wrapped in ApiResponse."
)
@RestController
@RequestMapping("/v1/watch-types")
@RequiredArgsConstructor
public class WatchTypeController {

    private final WatchTypeService watchTypeService;

    @Operation(summary = "Get all watch types", description = "Returns the list of watch types with pagination.")
    @GetMapping
    public ResponseEntity<ApiResponse<PageResult<WatchTypeResponse>>> getAllWatchTypes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResult<WatchTypeResponse> result = watchTypeService.getAllWatchTypes(page, size);
        return ResponseEntity.ok(ApiResponse.success("Retrieved all watch types successfully.", result));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PageResult<WatchTypeResponse>>> searchWatchTypes(
            @RequestParam(required = false) String name,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResult<WatchTypeResponse> result = watchTypeService.searchWatchTypes(name, page, size);
        return ResponseEntity.ok(ApiResponse.success("Search watch types successfully.", result));
    }

    @Operation(summary = "Get watch type by ID", description = "Returns a single watch type by its UUID.")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<WatchTypeResponse>> getWatchTypeById(
            @Parameter(description = "UUID of the watch type to retrieve", required = true)
            @PathVariable String id) {
        WatchTypeResponse response = watchTypeService.getWatchTypeById(id);
        return ResponseEntity.ok(ApiResponse.success("Watch type retrieved successfully.", response));
    }

    @Operation(summary = "Create a new watch type", description = "Creates a new watch type category.")
    @PostMapping
    public ResponseEntity<ApiResponse<WatchTypeResponse>> createWatchType(
            @Valid @RequestBody CreateWatchTypeRequest request) {
        WatchTypeResponse response = watchTypeService.createWatchType(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Watch type created successfully.", response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<WatchTypeResponse>> updateWatchType(
            @Parameter(description = "UUID of the watch type to update", required = true)
            @PathVariable String id,
            @Valid @RequestBody UpdateWatchTypeRequest request) {
        WatchTypeResponse response = watchTypeService.updateWatchType(id, request);
        return ResponseEntity.ok(ApiResponse.success("Watch type updated successfully.", response));
    }

    @Operation(summary = "Delete a watch type", description = "Soft-deletes a watch type category by UUID.")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteWatchType(
            @Parameter(description = "UUID of the watch type to delete", required = true)
            @PathVariable String id) {
        watchTypeService.deleteWatchType(id);
        return ResponseEntity.ok(ApiResponse.success("Watch type deleted successfully."));
    }
}
