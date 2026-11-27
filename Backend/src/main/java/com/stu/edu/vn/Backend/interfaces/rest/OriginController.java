package com.stu.edu.vn.Backend.interfaces.rest;

import com.stu.edu.vn.Backend.application.services.catalog.OriginService;
import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.interfaces.dto.ApiResponse;
import com.stu.edu.vn.Backend.interfaces.dto.origin.CreateOriginRequest;
import com.stu.edu.vn.Backend.interfaces.dto.origin.OriginResponse;
import com.stu.edu.vn.Backend.interfaces.dto.origin.UpdateOriginRequest;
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

/**
 * REST Controller cho tài nguyên {@code /origins}.
 * <p>
 * Trách nhiệm:
 * <ul>
 *   <li>Tiếp nhận HTTP request và validate đầu vào.</li>
 *   <li>Ủy thác toàn bộ logic nghiệp vụ cho {@link OriginService}.</li>
 *   <li>Bọc mọi phản hồi (thành công và thất bại) trong {@link ApiResponse}.</li>
 * </ul>
 * Lỗi tự động được xử lý bởi {@code GlobalExceptionHandler}.
 * </p>
 */
@Tag(
        name = "Origins",
        description = "CRUD operations for watch origins (countries of manufacture). " +
                      "All responses are wrapped in a uniform ApiResponse<T> envelope."
)
@RestController
@RequestMapping("/v1/origins")
@RequiredArgsConstructor
public class OriginController {

    private final OriginService originService;


    @Operation(
            summary = "Get all origins",
            description = "Returns the complete list of watch origin countries stored in the system."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Origins retrieved successfully",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ApiResponse.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "success": true,
                                      "message": "Retrieved all origins successfully.",
                                      "data": {
                                        "data": [
                                          { "id": "f47ac10b-58cc-4372-a567-0e02b2c3d479", "countryName": "Thụy Sỹ" }
                                        ],
                                        "currentPage": 0,
                                        "totalPages": 1,
                                        "totalElements": 1
                                      }
                                    }""")
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "500",
                    description = "Unexpected server error",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            examples = @ExampleObject(
                                    value = "{ \"success\": false, \"message\": \"An unexpected internal error occurred: ...\" }"
                            )
                    )
            )
    })
    @GetMapping
    public ResponseEntity<ApiResponse<PageResult<OriginResponse>>> getAllOrigins(
            // Tham số phân trang: trang hiện tại (mặc định 0) và kích thước trang (mặc định 10)
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResult<OriginResponse> result = originService.getAllOrigins(page, size);
        return ResponseEntity.ok(
                ApiResponse.success("Retrieved all origins successfully.", result)
        );
    }

    // ── GET /v1/origins/{id} ──────────────────────────────────────────────────

    @Operation(
            summary = "Get origin by ID",
            description = "Returns a single origin identified by its UUID. " +
                          "Returns 404 if the ID does not exist."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Origin found and returned",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ApiResponse.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "success": true,
                                      "message": "Origin retrieved successfully.",
                                      "data": { "id": "f47ac10b-58cc-4372-a567-0e02b2c3d479", "countryName": "Thụy Sỹ" }
                                    }""")
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Origin not found",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            examples = @ExampleObject(
                                    value = "{ \"success\": false, \"message\": \"Origin with id 'f47ac10b-...' was not found.\" }"
                            )
                    )
            )
    })
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<OriginResponse>> getOriginById(
            @Parameter(
                    description = "UUID of the origin to retrieve",
                    required = true,
                    example = "f47ac10b-58cc-4372-a567-0e02b2c3d479"
            )
            @PathVariable String id) {
        OriginResponse response = originService.getOriginById(id);
        return ResponseEntity.ok(
                ApiResponse.success("Origin retrieved successfully.", response)
        );
    }

    // ── POST /v1/origins ──────────────────────────────────────────────────────

    @Operation(
            summary = "Create a new origin",
            description = "Persists a new watch origin (country of manufacture). " +
                          "Returns 400 if the country name already exists or fails validation."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "201",
                    description = "Origin created successfully",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ApiResponse.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "success": true,
                                      "message": "Origin created successfully.",
                                      "data": { "id": "f47ac10b-58cc-4372-a567-0e02b2c3d479", "countryName": "Thụy Sỹ" }
                                    }""")
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Validation error or duplicate country name",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            examples = {
                                    @ExampleObject(
                                            name = "Duplicate country name",
                                            value = "{ \"success\": false, \"message\": \"Origin with country name 'Thụy Sỹ' already exists.\" }"
                                    ),
                                    @ExampleObject(
                                            name = "Blank field",
                                            value = "{ \"success\": false, \"message\": \"countryName: Country name must not be blank\" }"
                                    )
                            }
                    )
            )
    })
    @PostMapping
    public ResponseEntity<ApiResponse<OriginResponse>> createOrigin(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Country name for the new origin",
                    required = true,
                    content = @Content(
                            examples = @ExampleObject(value = "{ \"countryName\": \"Thụy Sỹ\" }")
                    )
            )
            @Valid @RequestBody CreateOriginRequest request) {
        OriginResponse response = originService.createOrigin(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Origin created successfully.", response));
    }

    // ── PUT /v1/origins/{id} ──────────────────────────────────────────────────
    // Ghi chú: @Operation và @ApiResponses đã được xóa khỏi endpoint này theo yêu cầu.

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<OriginResponse>> updateOrigin(
            @Parameter(
                    description = "UUID of the origin to update",
                    required = true,
                    example = "f47ac10b-58cc-4372-a567-0e02b2c3d479"
            )
            @PathVariable String id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Updated country name",
                    required = true,
                    content = @Content(
                            examples = @ExampleObject(value = "{ \"countryName\": \"Đức\" }")
                    )
            )
            @Valid @RequestBody UpdateOriginRequest request) {
        OriginResponse response = originService.updateOrigin(id, request);
        return ResponseEntity.ok(
                ApiResponse.success("Origin updated successfully.", response)
        );
    }

    // ── DELETE /v1/origins/{id} ───────────────────────────────────────────────

    @Operation(
            summary = "Delete an origin",
            description = "Soft-deletes an origin by its UUID (sets deletedAt timestamp). " +
                          "Returns 404 if the ID does not exist or was already deleted."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Origin deleted successfully",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            examples = @ExampleObject(
                                    value = "{ \"success\": true, \"message\": \"Origin deleted successfully.\" }"
                            )
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Origin not found",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            examples = @ExampleObject(
                                    value = "{ \"success\": false, \"message\": \"Origin with id 'f47ac10b-...' was not found.\" }"
                            )
                    )
            )
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteOrigin(
            @Parameter(
                    description = "UUID of the origin to delete",
                    required = true,
                    example = "f47ac10b-58cc-4372-a567-0e02b2c3d479"
            )
            @PathVariable String id) {
        originService.deleteOrigin(id);
        return ResponseEntity.ok(
                ApiResponse.success("Origin deleted successfully.")
        );
    }
}
