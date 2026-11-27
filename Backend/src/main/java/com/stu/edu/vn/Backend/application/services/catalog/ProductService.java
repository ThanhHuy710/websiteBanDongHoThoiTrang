package com.stu.edu.vn.Backend.application.services.catalog;

import java.math.BigDecimal;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;
import com.stu.edu.vn.Backend.domain.model.Brand;
import com.stu.edu.vn.Backend.domain.model.Category;
import com.stu.edu.vn.Backend.domain.model.DialShape;
import com.stu.edu.vn.Backend.domain.model.GlassMaterial;
import com.stu.edu.vn.Backend.domain.model.MovementType;
import com.stu.edu.vn.Backend.domain.model.Product;
import com.stu.edu.vn.Backend.domain.model.ProductVariant;
import com.stu.edu.vn.Backend.domain.model.StrapMaterial;
import com.stu.edu.vn.Backend.domain.model.Style;
import com.stu.edu.vn.Backend.domain.model.WatchType;
import com.stu.edu.vn.Backend.domain.repository.BrandRepository;
import com.stu.edu.vn.Backend.domain.repository.CategoryRepository;
import com.stu.edu.vn.Backend.domain.repository.DialShapeRepository;
import com.stu.edu.vn.Backend.domain.repository.GlassMaterialRepository;
import com.stu.edu.vn.Backend.domain.repository.MovementTypeRepository;
import com.stu.edu.vn.Backend.domain.repository.ProductRepository;
import com.stu.edu.vn.Backend.domain.repository.ProductVariantRepository;
import com.stu.edu.vn.Backend.domain.repository.StrapMaterialRepository;
import com.stu.edu.vn.Backend.domain.repository.StyleRepository;
import com.stu.edu.vn.Backend.domain.repository.WatchTypeRepository;
import com.stu.edu.vn.Backend.domain.service.ProductDomainService;
import com.stu.edu.vn.Backend.domain.service.ProductVariantDomainService;
import com.stu.edu.vn.Backend.interfaces.dto.product.CreateProductRequest;
import com.stu.edu.vn.Backend.interfaces.dto.product.CreateProductVariantRequest;
import com.stu.edu.vn.Backend.interfaces.dto.product.ProductResponse;
import com.stu.edu.vn.Backend.interfaces.dto.product.ProductVariantResponse;
import com.stu.edu.vn.Backend.interfaces.dto.product.UpdateProductRequest;
import com.stu.edu.vn.Backend.interfaces.dto.product.UpdateProductVariantRequest;
import com.stu.edu.vn.Backend.interfaces.mapper.ProductMapper;
import com.stu.edu.vn.Backend.interfaces.mapper.ProductVariantMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


// Quản lý sản phẩm, biến thể, thuộc tính và danh sách bán chạy.
@Service
@RequiredArgsConstructor
public class ProductService {

    private static final String MEN_WATCH_TYPE_ID = "type-01";
    private static final String WOMEN_WATCH_TYPE_ID = "type-02";
    private static final int DEFAULT_TOP_SELLING_LIMIT = 8;
    private static final int MAX_TOP_SELLING_LIMIT = 12;



    private final ProductRepository productRepository;
    private final ProductVariantRepository productVariantRepository;



    private final BrandRepository brandRepository;
    private final CategoryRepository categoryRepository;
    private final WatchTypeRepository watchTypeRepository;
    private final MovementTypeRepository movementTypeRepository;
    private final DialShapeRepository dialShapeRepository;
    private final StyleRepository styleRepository;
    private final GlassMaterialRepository glassMaterialRepository;
    private final StrapMaterialRepository strapMaterialRepository;



    private final ProductDomainService productDomainService;
    private final ProductVariantDomainService productVariantDomainService;



    private final ProductMapper productMapper;
    private final ProductVariantMapper productVariantMapper;




    @Transactional(readOnly = true)
    // Lấy danh sách sản phẩm và map đầy đủ biến thể sang response.
    public PageResult<ProductResponse> getAllProducts(int page, int size) {
        PageResult<Product> productPage = productRepository.findAll(page, size);

        // ListProduct.stream(),chuyển từ ListProduct->ProductResponse thông qua buildProductResponseWithNames
        List<ProductResponse> responseList = productPage.getData().stream()
                .map(this::buildProductResponseWithNames)
                .toList();

        return new PageResult<>(
                responseList,
                productPage.getCurrentPage(),
                productPage.getTotalPages(),
                productPage.getTotalElements()
        );
    }


    @Transactional(readOnly = true)
    // Tìm kiếm sản phẩm theo thuộc tính, khoảng giá và phân trang.
    public PageResult<ProductResponse> searchAdvanced(String keyword, List<String> categoryIds, List<String> brandIds, List<String> watchTypeIds, List<String> movementTypeIds, List<String> styleIds, List<String> glassMaterialIds, List<String> dialShapeIds, String strapMaterialId, BigDecimal minPrice, BigDecimal maxPrice, int page, int size) {
        // Handle empty lists to avoid SQL errors with IN clause
        categoryIds = (categoryIds != null && categoryIds.isEmpty()) ? null : categoryIds;
        brandIds = (brandIds != null && brandIds.isEmpty()) ? null : brandIds;
        watchTypeIds = (watchTypeIds != null && watchTypeIds.isEmpty()) ? null : watchTypeIds;
        movementTypeIds = (movementTypeIds != null && movementTypeIds.isEmpty()) ? null : movementTypeIds;
        styleIds = (styleIds != null && styleIds.isEmpty()) ? null : styleIds;
        glassMaterialIds = (glassMaterialIds != null && glassMaterialIds.isEmpty()) ? null : glassMaterialIds;
        dialShapeIds = (dialShapeIds != null && dialShapeIds.isEmpty()) ? null : dialShapeIds;

        PageResult<Product> productPage = productRepository.searchAdvanced(keyword, categoryIds, brandIds, watchTypeIds, movementTypeIds, styleIds, glassMaterialIds, dialShapeIds, strapMaterialId, minPrice, maxPrice, page, size);
        
        List<ProductResponse> responseList = productPage.getData().stream()
                .map(this::buildFullProductResponse)
                .toList();
                
        return new PageResult<>(
                responseList,
                productPage.getCurrentPage(),
                productPage.getTotalPages(),
                productPage.getTotalElements()
        );
    }


    @Transactional(readOnly = true)
    // Lấy chi tiết sản phẩm kèm đầy đủ quan hệ hiển thị.
    public ProductResponse getProductById(String id) {
        Product product = findProductOrThrow(id);
        return buildFullProductResponse(product);
    }

    /**
     * Tạo mới sản phẩm kèm theo danh sách biến thể trong cùng một transaction.
     *
     * @param request DTO yêu cầu tạo mới
     * @return ProductResponse với đầy đủ thông tin sau khi lưu
     */
    @Transactional
    // Tạo sản phẩm và toàn bộ biến thể trong cùng transaction.
    public ProductResponse createProduct(CreateProductRequest request) {


        // Bước 1: Nạp các thuộc tính liên quan của sản phẩm.
        Category category = resolveCategory(request.getCategoryId());
        Brand brand = brandRepository.findById(request.getBrandId())
                .orElseThrow(() -> new BusinessException(ErrorCode.BRAND_NOT_FOUND));
        WatchType watchType = resolveWatchType(request.getWatchTypeId());
        MovementType movementType = resolveMovementType(request.getMovementTypeId());
        DialShape dialShape = resolveDialShape(request.getDialShapeId());
        Style style = resolveStyle(request.getStyleId());
        GlassMaterial glassMaterial = resolveGlassMaterial(request.getGlassMaterialId());


        // Bước 2: Map và kiểm tra dữ liệu sản phẩm chính.
        Product product = productMapper.requestToDomain(request);
        product.setCategory(category);
        product.setBrand(brand);
        product.setWatchType(watchType);
        product.setMovementType(movementType);
        product.setDialShape(dialShape);
        product.setStyle(style);
        product.setGlassMaterial(glassMaterial);
        product.setCreatedAt(LocalDateTime.now());
        productDomainService.validateForCreation(product);


        // Bước 3: Bảo đảm danh sách biến thể không trùng SKU.
        List<String> skusInRequest = request.getVariants().stream()
                .map(CreateProductVariantRequest::getSku)
                .toList();
        productVariantDomainService.validateSkuListNoDuplicate(skusInRequest);


        List<StrapMaterial> strapMaterials = new ArrayList<>();
        List<ProductVariant> variantDomainList = new ArrayList<>();

        // Bước 4: Tạo từng biến thể với tồn kho ban đầu bằng không.
        for (CreateProductVariantRequest variantRequest : request.getVariants()) {
            // Kiểm tra chất liệu dây của biến thể tồn tại.
            StrapMaterial strapMaterial = resolveStrapMaterial(variantRequest.getStrapMaterialId());
            // Kiểm tra SKU chưa được biến thể khác sử dụng.
            productVariantDomainService.validateSkuUniquenessForCreation(variantRequest.getSku());

            // Build variant domain model với UUID mới
            ProductVariant variant = productVariantMapper.requestToDomain(variantRequest);
            variant.setProduct(product);
            variant.setStrapMaterial(strapMaterial);
            variant.setQuantity(0);

            strapMaterials.add(strapMaterial);
            variantDomainList.add(variant);
        }


        product.setVariants(variantDomainList);


        // Bước 5: Lưu toàn bộ aggregate sản phẩm và biến thể.
        Product savedProduct = productRepository.save(product);


        return buildProductResponseFromSaved(savedProduct, brand, watchType, movementType,
                dialShape, style, glassMaterial, strapMaterials);
    }

    /**
     * Cập nhật sản phẩm và thay thế toàn bộ danh sách biến thể trong cùng một transaction.
     *
     * @param id      UUID của sản phẩm cần cập nhật
     * @param request DTO yêu cầu cập nhật
     * @return ProductResponse với thông tin đã cập nhật
     */
    @Transactional
    // Cập nhật sản phẩm và đồng bộ toàn bộ danh sách biến thể.
    public ProductResponse updateProduct(String id, UpdateProductRequest request) {


        // Bước 1: Nạp sản phẩm hiện tại và các thuộc tính liên quan.
        Product existingProduct = findProductOrThrow(id);


        Category category = resolveCategory(request.getCategoryId());
        Brand brand = brandRepository.findById(request.getBrandId())
                .orElseThrow(() -> new BusinessException(ErrorCode.BRAND_NOT_FOUND));
        WatchType watchType = resolveWatchType(request.getWatchTypeId());
        MovementType movementType = resolveMovementType(request.getMovementTypeId());
        DialShape dialShape = resolveDialShape(request.getDialShapeId());
        Style style = resolveStyle(request.getStyleId());
        GlassMaterial glassMaterial = resolveGlassMaterial(request.getGlassMaterialId());


        // Bước 2: Tạo snapshot để kiểm tra quy tắc cập nhật domain.
        Product updatedSnapshot = new Product(
                existingProduct.getId(), request.getName(), brand,
                watchType, movementType, dialShape,
                style, glassMaterial, request.getWaterResistance(),
                request.getDialSize(), request.getDetailedDescription(), request.getWarrantyMonths(),
                existingProduct.getCreatedAt(), existingProduct.getDeletedAt()
        );
        updatedSnapshot.setCategory(category);
        productDomainService.validateForUpdate(existingProduct, updatedSnapshot);


        // Bước 3: Cập nhật thông tin sản phẩm chính.
        productMapper.updateDomainFromRequest(request, existingProduct);
        existingProduct.setCategory(category);
        existingProduct.setBrand(brand);
        existingProduct.setWatchType(watchType);
        existingProduct.setMovementType(movementType);
        existingProduct.setDialShape(dialShape);
        existingProduct.setStyle(style);
        existingProduct.setGlassMaterial(glassMaterial);


        List<ProductVariant> existingVariants = existingProduct.getVariants();
        List<ProductVariant> newVariantList = new ArrayList<>();


        // Bước 4: Kiểm tra SKU trong toàn bộ request không bị trùng.
        List<String> skusInRequest = request.getVariants().stream()
                .map(UpdateProductVariantRequest::getSku)
                .toList();
        productVariantDomainService.validateSkuListNoDuplicate(skusInRequest);

        List<StrapMaterial> strapMaterials = new ArrayList<>();

        // Bước 5: Cập nhật biến thể cũ hoặc tạo biến thể mới.
        for (UpdateProductVariantRequest variantRequest : request.getVariants()) {
            StrapMaterial strapMaterial = resolveStrapMaterial(variantRequest.getStrapMaterialId());

            ProductVariant variant;
            if (variantRequest.getId() != null && !variantRequest.getId().trim().isEmpty()) {
                // UPDATE variant hiện tại
                variant = existingVariants.stream()
                        .filter(v -> v.getId().equals(variantRequest.getId()))
                        .findFirst()
                        .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_VARIANT_NOT_FOUND));

                productVariantDomainService.validateSkuUniquenessForUpdate(variantRequest.getSku(), variant.getId());
                productVariantMapper.updateDomainFromRequest(variantRequest, variant);
            } else {
                // CREATE variant mới
                productVariantDomainService.validateSkuUniquenessForCreation(variantRequest.getSku());

                variant = productVariantMapper.requestToDomain(variantRequest);
                variant.setProduct(existingProduct);
                variant.setQuantity(0);
            }

            variant.setStrapMaterial(strapMaterial);
            strapMaterials.add(strapMaterial);
            newVariantList.add(variant);
        }


        // Bước 6: Xóa mềm các biến thể không còn trong request.
        for (ProductVariant existingVariant : existingVariants) {
            boolean keep = newVariantList.stream()
                    .anyMatch(v -> existingVariant.getId().equals(v.getId()));
            if (!keep) {
                productVariantRepository.softDeleteById(existingVariant.getId());
            }
        }

        // Bước 7: Thay danh sách biến thể và lưu aggregate.
        existingProduct.getVariants().clear();
        existingProduct.getVariants().addAll(newVariantList);
        Product savedProduct = productRepository.save(existingProduct);


        return buildProductResponseFromSaved(savedProduct, brand, watchType, movementType,
                dialShape, style, glassMaterial, strapMaterials);
    }


    @Transactional
    // Xóa mềm sản phẩm và toàn bộ biến thể trực thuộc.
    public void deleteProduct(String id) {
        findProductOrThrow(id);
        productVariantRepository.softDeleteAllByProductId(id);
        productRepository.softDeleteById(id);
    }

    @Transactional
    // Cập nhật ảnh biến thể và trả URL cũ để hỗ trợ dọn tệp.
    public String updateVariantImageUrl(String variantId, String imageUrl) {
        ProductVariant variant = productVariantRepository.findById(variantId)
                .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_VARIANT_NOT_FOUND));
        String oldUrl = variant.getImageUrl();
        variant.setImageUrl(imageUrl);
        productVariantRepository.save(variant);
        return oldUrl;
    }




    // Tìm sản phẩm hoạt động hoặc báo lỗi không tồn tại.
    private Product findProductOrThrow(String id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));
    }

    @Transactional(readOnly = true)
    // Lấy danh sách đồng hồ nam bán chạy.
    public List<ProductResponse> getTopSellingMenWatches(int limit) {
        return getTopSellingWatches(MEN_WATCH_TYPE_ID, limit);
    }

    @Transactional(readOnly = true)
    // Lấy danh sách đồng hồ nữ bán chạy.
    public List<ProductResponse> getTopSellingWomenWatches(int limit) {
        return getTopSellingWatches(WOMEN_WATCH_TYPE_ID, limit);
    }

    // Giới hạn số lượng và truy vấn đồng hồ bán chạy theo đối tượng.
    private List<ProductResponse> getTopSellingWatches(String watchTypeId, int requestedLimit) {
        int limit = requestedLimit <= 0
                ? DEFAULT_TOP_SELLING_LIMIT
                : Math.min(requestedLimit, MAX_TOP_SELLING_LIMIT);
        return productRepository.findTopSellingWatches(watchTypeId, limit).stream()
                .map(this::buildFullProductResponse)
                .toList();
    }

    // Nạp danh mục khi request có cung cấp ID.
    private Category resolveCategory(String id) {
        if (!hasText(id)) {
            return null;
        }
        return categoryRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.CATEGORY_NOT_FOUND));
    }

    // Nạp loại đồng hồ khi request có cung cấp ID.
    private WatchType resolveWatchType(String id) {
        if (!hasText(id)) {
            return null;
        }
        return watchTypeRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.WATCH_TYPE_NOT_FOUND));
    }

    // Nạp loại máy khi request có cung cấp ID.
    private MovementType resolveMovementType(String id) {
        if (!hasText(id)) {
            return null;
        }
        return movementTypeRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.MOVEMENT_TYPE_NOT_FOUND));
    }

    // Nạp hình dáng mặt số khi request có cung cấp ID.
    private DialShape resolveDialShape(String id) {
        if (!hasText(id)) {
            return null;
        }
        return dialShapeRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.DIAL_SHAPE_NOT_FOUND));
    }

    // Nạp phong cách khi request có cung cấp ID.
    private Style resolveStyle(String id) {
        if (!hasText(id)) {
            return null;
        }
        return styleRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.STYLE_NOT_FOUND));
    }

    // Nạp chất liệu kính khi request có cung cấp ID.
    private GlassMaterial resolveGlassMaterial(String id) {
        if (!hasText(id)) {
            return null;
        }
        return glassMaterialRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.GLASS_MATERIAL_NOT_FOUND));
    }

    // Nạp chất liệu dây khi request có cung cấp ID.
    private StrapMaterial resolveStrapMaterial(String id) {
        if (!hasText(id)) {
            return null;
        }
        return strapMaterialRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.STRAP_MATERIAL_NOT_FOUND));
    }

    // Xác định ID quan hệ có giá trị để tra cứu.
    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }


    // Map sản phẩm vừa lưu sang response hoàn chỉnh.
    private ProductResponse buildProductResponseFromSaved(
            Product savedProduct, Brand brand, WatchType watchType, MovementType movementType,
            DialShape dialShape, Style style, GlassMaterial glassMaterial,
            List<StrapMaterial> strapMaterials) {
        return productMapper.domainToResponse(savedProduct);
    }


    // Map sản phẩm danh sách sang response hiển thị.
    private ProductResponse buildProductResponseWithNames(Product product) {
        return productMapper.domainToResponse(product);
    }

    // Map chi tiết sản phẩm sang response đầy đủ.
    private ProductResponse buildFullProductResponse(Product product) {
        return productMapper.domainToResponse(product);
    }
}
