package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.stu.edu.vn.Backend.infrastructure.persistence.entity.BranchEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface BranchJpaRepository extends JpaRepository<BranchEntity, String> {

    Optional<BranchEntity> findByIdAndDeletedAtIsNull(String id);

    Optional<BranchEntity> findByWarehouse_IdAndDeletedAtIsNull(String warehouseId);

    default Optional<BranchEntity> findByWarehouseId(String warehouseId) {
        return findByWarehouse_IdAndDeletedAtIsNull(warehouseId);
    }

    default Optional<BranchEntity> findByWarehouseIdAndDeletedAtIsNull(String warehouseId) {
        return findByWarehouse_IdAndDeletedAtIsNull(warehouseId);
    }

    boolean existsByIdAndDeletedAtIsNull(String id);

    Page<BranchEntity> findAllByDeletedAtIsNull(Pageable pageable);


    List<BranchEntity> findByIdInAndDeletedAtIsNull(List<String> ids);

    @Query(value = """
    SELECT b.*,
    (
    6371 * acos(
    cos(radians(:customerLat))
    * cos(radians(b.lat))
    * cos(radians(b.lng) - radians(:customerLng))
    +
    sin(radians(:customerLat))
    * sin(radians(b.lat))
    )
    ) AS distance
    FROM branches b
    WHERE b.deleted_at IS NULL
    ORDER BY distance ASC
    LIMIT 3
    """, nativeQuery = true)
    List<BranchEntity> findTop3NearestBranches(
            @Param("customerLat") Double customerLat,
            @Param("customerLng") Double customerLng
    );
}
