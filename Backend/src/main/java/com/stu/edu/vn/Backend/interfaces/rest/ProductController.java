package com.stu.edu.vn.Backend.interfaces.rest;

import java.util.List;

import com.stu.edu.vn.Backend.application.services.catalog.ProductService;
import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.interfaces.dto.ApiResponse;
import com.stu.edu.vn.Backend.interfaces.dto.product.CreateProductRequest;
import com.stu.edu.vn.Backend.interfaces.dto.product.ProductResponse;
import com.stu.edu.vn.Backend.interfaces.dto.product.UpdateProductRequest;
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
import java.math.BigDecimal;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST Controller cung cấp các API quản lý Sản phẩm (Products).
 *
 * <p>Quy tắc kiến trúc bắt buộc:</p>
 * <ul>
 *   <li>Controller chỉ nhận request, gọi ApplicationService, bọc kết quả vào {@code ApiResponse}.</li>
 *   <li>TUYỆT ĐỐI không chứa bất kỳ logic nghiệp vụ nào.</li>
 * </ul>
 *
 * <p><b>Lưu ý quan trọng về POST/PUT:</b> Cả hai đều nhận một {@code CreateProductRequest}/
 * {@code UpdateProductRequest} chứa danh sách variants lồng nhau.
 * Toàn bộ được xử lý trong một {@code @Transactional} duy nhất tại {@link ProductService}.</p>
 */
@Tag(
        name = "Products",
        description = "CRUD operations for watch products with variants. " +
                "Create/Update accepts a nested list of product variants and processes them in a single transaction."
)
@RestController
@RequestMapping("/v1/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    // ── GET All (Phân trang) ───────────────────────────────────────────────────

    @Operation(
            summary = "Get all products",
            description = "Returns a paginated list of watch products. " +
                    "Each item includes denormalized names (brandName, watchTypeName, etc.) " +
                    "but does NOT include variants list to avoid N+1 query. Use GET /{id} for full details."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Products retrieved successfully",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ApiResponse.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "success": true,
                                      "message": "Lấy danh sách sản phẩm thành công.",
                                      "data": {
                                        "data": [
                                          {
                                            "id": "uuid-1",
                                            "name": "Tissot Le Locle Powermatic 80",
                                            "brandId": "uuid-brand",
                                            "brandName": "Tissot",
                                            "watchTypeName": "Đồng hồ Nam",
                                            "movementTypeName": "Automatic (Cơ tự động)",
                                            "dialShapeName": "Mặt tròn",
                                            "styleName": "Sang trọng",
                                            "glassMaterialName": "Kính Sapphire",
                                            "waterResistance": "3 ATM",
                                            "dialSize": "40 mm",
                                            "variants": null
                                          }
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
    public ResponseEntity<ApiResponse<PageResult<ProductResponse>>> getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResult<ProductResponse> result = productService.getAllProducts(page, size);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách sản phẩm thành công.", result));
    }

    // ── GET Search (Nâng cao) ─────────────────────────────────────────────────

    @Operation(summary = "Get top-selling men's watches")
    @GetMapping("/top-selling/men")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getTopSellingMenWatches(
            @RequestParam(defaultValue = "8") int limit) {
        return ResponseEntity.ok(ApiResponse.success(
                "Lấy danh sách đồng hồ nam bán chạy thành công.",
                productService.getTopSellingMenWatches(limit)
        ));
    }

    @Operation(summary = "Get top-selling women's watches")
    @GetMapping("/top-selling/women")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getTopSellingWomenWatches(
            @RequestParam(defaultValue = "8") int limit) {
        return ResponseEntity.ok(ApiResponse.success(
                "Lấy danh sách đồng hồ nữ bán chạy thành công.",
                productService.getTopSellingWomenWatches(limit)
        ));
    }

    @Operation(
            summary = "Search products with filters",
            description = "Returns a paginated list of products matching search criteria. Includes variants."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Search successful")
    })
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PageResult<ProductResponse>>> searchAdvanced(
            @Parameter(description = "Search keyword (by name)", example = "casio")
            @RequestParam(required = false) String keyword,
            @Parameter(description = "Category ID filter", example = "uuid-category")
            @RequestParam(required = false) List<String> categoryIds,
            @Parameter(description = "Brand ID filter", example = "uuid-brand")
            @RequestParam(required = false) List<String> brandIds,
            @Parameter(description = "Watch Type ID filter", example = "uuid-nam")
            @RequestParam(required = false) List<String> watchTypeIds,
            @Parameter(description = "Movement Type ID filter", example = "uuid-automatic")
            @RequestParam(required = false) List<String> movementTypeIds,
            @Parameter(description = "Style ID filter", example = "uuid-style")
            @RequestParam(required = false) List<String> styleIds,
            @Parameter(description = "Glass Material ID filter", example = "uuid-glass")
            @RequestParam(required = false) List<String> glassMaterialIds,
            @Parameter(description = "Dial Shape ID filter", example = "uuid-shape")
            @RequestParam(required = false) List<String> dialShapeIds,
            @Parameter(description = "Strap Material ID filter", example = "uuid-strap")
            @RequestParam(required = false) String strapMaterialId,
            @Parameter(description = "Minimum price filter", example = "1000000")
            @RequestParam(required = false) BigDecimal minPrice,
            @Parameter(description = "Maximum price filter", example = "50000000")
            @RequestParam(required = false) BigDecimal maxPrice,
            @Parameter(description = "Page number (0-indexed)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Number of items per page", example = "12")
            @RequestParam(defaultValue = "12") int size
    ) {
        PageResult<ProductResponse> products = productService.searchAdvanced(keyword, categoryIds, brandIds, watchTypeIds, movementTypeIds, styleIds, glassMaterialIds, dialShapeIds, strapMaterialId, minPrice, maxPrice, page, size);
        return ResponseEntity.ok(ApiResponse.success("Advanced search successful", products));
    }

    // ── GET By ID (Chi tiết + Variants) ───────────────────────────────────────

    @Operation(
            summary = "Get product by ID",
            description = "Returns full product details including all active variants with denormalized names."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Product retrieved successfully"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Product not found"
            )
    })
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> getProductById(
            @Parameter(description = "UUID của sản phẩm cần xem chi tiết", required = true)
            @PathVariable String id) {
        ProductResponse response = productService.getProductById(id);
        return ResponseEntity.ok(ApiResponse.success("Lấy thông tin sản phẩm thành công.", response));
    }

    // ── POST (Tạo mới Product + Variants trong 1 Transaction) ─────────────────

    @Operation(
            summary = "Create a new product with variants",
            description = "Creates a new watch product together with its variant list in a single database transaction. " +
                    "Validates all 6 foreign keys and checks SKU uniqueness before saving."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "201",
                    description = "Product created successfully",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ApiResponse.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "success": true,
                                      "message": "Tạo sản phẩm thành công.",
                                      "data": {
                                        "id": "uuid-1",
                                        "name": "Tissot Le Locle Powermatic 80",
                                        "brandName": "Tissot",
                                        "variants": [
                                          {
                                            "id": "uuid-v1",
                                            "sku": "T006.407.11.033.00",
                                            "strapMaterialName": "Thép không gỉ 316L",
                                            "colorScheme": "Mặt số xanh navy, dây thép",
                                            "listedPrice": 15900000,
                                            "quantity": 5
                                          }
                                        ]
                                      }
                                    }""")
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Foreign key not found (brand, watchType, etc.)"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "409",
                    description = "Product name or SKU already exists"
            )
    })
    @PostMapping
    public ResponseEntity<ApiResponse<ProductResponse>> createProduct(
            @Valid @RequestBody CreateProductRequest request) {
        ProductResponse response = productService.createProduct(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Tạo sản phẩm thành công.", response));
    }

    // ── PUT (Cập nhật Product + Thay thế toàn bộ Variants) ───────────────────

    @Operation(
            summary = "Update product and replace all variants",
            description = "Updates product information and replaces ALL existing variants with the new list. " +
                    "Old variants are soft-deleted. New variants are validated and created in the same transaction."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Product updated successfully"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Product or foreign key not found"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "409",
                    description = "Product name or SKU conflict"
            )
    })
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> updateProduct(
            @Parameter(description = "UUID của sản phẩm cần cập nhật", required = true)
            @PathVariable String id,
            @Valid @RequestBody UpdateProductRequest request) {
        ProductResponse response = productService.updateProduct(id, request);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật sản phẩm thành công.", response));
    }

    // ── DELETE (Soft Delete Product + tất cả Variants) ────────────────────────

    @Operation(
            summary = "Soft-delete a product",
            description = "Soft-deletes the product AND all its variants by setting deleted_at = NOW(). No physical deletion."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Product deleted successfully"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Product not found"
            )
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(
            @Parameter(description = "UUID của sản phẩm cần xóa mềm", required = true)
            @PathVariable String id) {
        productService.deleteProduct(id);
        return ResponseEntity.ok(ApiResponse.success("Xóa sản phẩm thành công."));
    }
}
