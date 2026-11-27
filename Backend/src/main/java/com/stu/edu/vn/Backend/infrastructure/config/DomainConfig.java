package com.stu.edu.vn.Backend.infrastructure.config;

import com.stu.edu.vn.Backend.domain.repository.BrandRepository;
import com.stu.edu.vn.Backend.domain.repository.DialShapeRepository;
import com.stu.edu.vn.Backend.domain.repository.GlassMaterialRepository;
import com.stu.edu.vn.Backend.domain.repository.MovementTypeRepository;
import com.stu.edu.vn.Backend.domain.repository.OriginRepository;
import com.stu.edu.vn.Backend.domain.repository.ProductRepository;
import com.stu.edu.vn.Backend.domain.repository.ProductVariantRepository;
import com.stu.edu.vn.Backend.domain.repository.StrapMaterialRepository;
import com.stu.edu.vn.Backend.domain.repository.StyleRepository;
import com.stu.edu.vn.Backend.domain.repository.WatchTypeRepository;
import com.stu.edu.vn.Backend.domain.service.BrandDomainService;
import com.stu.edu.vn.Backend.domain.service.DialShapeDomainService;
import com.stu.edu.vn.Backend.domain.service.GlassMaterialDomainService;
import com.stu.edu.vn.Backend.domain.service.MovementTypeDomainService;
import com.stu.edu.vn.Backend.domain.service.OriginDomainService;
import com.stu.edu.vn.Backend.domain.service.ProductDomainService;
import com.stu.edu.vn.Backend.domain.service.ProductVariantDomainService;
import com.stu.edu.vn.Backend.domain.service.StrapMaterialDomainService;
import com.stu.edu.vn.Backend.domain.service.StyleDomainService;
import com.stu.edu.vn.Backend.domain.service.WatchTypeDomainService;
import com.stu.edu.vn.Backend.domain.service.WarrantyClaimPolicy;
import com.stu.edu.vn.Backend.domain.repository.UserRepository;
import com.stu.edu.vn.Backend.domain.service.UserDomainService;
import com.stu.edu.vn.Backend.domain.repository.ElectronicWarrantyRepository;
import com.stu.edu.vn.Backend.domain.service.ElectronicWarrantyDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DomainConfig {

    @Bean
    public OriginDomainService originDomainService(OriginRepository originRepository) {
        return new OriginDomainService(originRepository);
    }

    @Bean
    public BrandDomainService brandDomainService(BrandRepository brandRepository) {
        return new BrandDomainService(brandRepository);
    }

    @Bean
    public WatchTypeDomainService watchTypeDomainService(WatchTypeRepository watchTypeRepository) {
        return new WatchTypeDomainService(watchTypeRepository);
    }

    @Bean
    public MovementTypeDomainService movementTypeDomainService(MovementTypeRepository movementTypeRepository) {
        return new MovementTypeDomainService(movementTypeRepository);
    }

    @Bean
    public DialShapeDomainService dialShapeDomainService(DialShapeRepository dialShapeRepository) {
        return new DialShapeDomainService(dialShapeRepository);
    }

    @Bean
    public StyleDomainService styleDomainService(StyleRepository styleRepository) {
        return new StyleDomainService(styleRepository);
    }

    @Bean
    public GlassMaterialDomainService glassMaterialDomainService(GlassMaterialRepository glassMaterialRepository) {
        return new GlassMaterialDomainService(glassMaterialRepository);
    }

    @Bean
    public StrapMaterialDomainService strapMaterialDomainService(StrapMaterialRepository strapMaterialRepository) {
        return new StrapMaterialDomainService(strapMaterialRepository);
    }

    @Bean
    public ProductDomainService productDomainService(ProductRepository productRepository) {
        return new ProductDomainService(productRepository);
    }

    @Bean
    public ProductVariantDomainService productVariantDomainService(ProductVariantRepository productVariantRepository) {
        return new ProductVariantDomainService(productVariantRepository);
    }

    @Bean
    public UserDomainService userDomainService(UserRepository userRepository) {
        return new UserDomainService(userRepository);
    }

    @Bean
    public ElectronicWarrantyDomainService electronicWarrantyDomainService(ElectronicWarrantyRepository electronicWarrantyRepository) {
        return new ElectronicWarrantyDomainService(electronicWarrantyRepository);
    }

    @Bean
    public WarrantyClaimPolicy warrantyClaimPolicy() {
        return new WarrantyClaimPolicy();
    }
}
