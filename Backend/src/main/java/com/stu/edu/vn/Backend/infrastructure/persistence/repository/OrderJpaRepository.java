package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import java.math.BigDecimal;

import com.stu.edu.vn.Backend.infrastructure.persistence.entity.OrderEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.List;
import jakarta.persistence.LockModeType;

public interface OrderJpaRepository extends JpaRepository<OrderEntity, String> {

    Page<OrderEntity> findAllByDeletedAtIsNull(Pageable pageable);

    @Query("SELECT o FROM OrderEntity o LEFT JOIN o.user u WHERE (:branchId IS NULL OR :branchId = '' OR o.branch.id = :branchId) " +
           "AND (:status IS NULL OR :status = '' OR o.status = :status) " +
           "AND (:customerName IS NULL OR :customerName = '' OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :customerName, '%'))) " +
           "AND o.deletedAt IS NULL")
    Page<OrderEntity> searchOrders(@Param("branchId") String branchId, 
                                   @Param("status") String status, 
                                   @Param("customerName") String customerName, 
                                   Pageable pageable);

    @Query("SELECT o FROM OrderEntity o LEFT JOIN o.user u WHERE (:branchId IS NULL OR :branchId = '' OR o.branch.id = :branchId) " +
           "AND (:status IS NULL OR :status = '' OR o.status = :status) " +
           "AND (:customerName IS NULL OR :customerName = '' OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :customerName, '%'))) " +
           "AND o.deletedAt IS NULL")
    Page<OrderEntity> searchOrdersAdvanced(@Param("branchId") String branchId, 
                                           @Param("status") String status, 
                                           @Param("customerName") String customerName, 
                                           Pageable pageable);

    Optional<OrderEntity> findByIdAndDeletedAtIsNull(String id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT o FROM OrderEntity o WHERE o.id = :id AND o.deletedAt IS NULL")
    Optional<OrderEntity> findByIdWithLock(@Param("id") String id);

    Page<OrderEntity> findByUserIdAndDeletedAtIsNull(String userId, Pageable pageable);

    @Query("""
            SELECT COALESCE(SUM(o.totalAmount), 0)
            FROM OrderEntity o
            WHERE o.user.id = :userId
              AND o.status = 'DELIVERED'
              AND o.deletedAt IS NULL
            """)
    //tính tổng các đơn có trạng thái DELIVERED
    BigDecimal sumDeliveredAmountByUserId(@Param("userId") String userId);

    @Query("SELECT SUM(o.totalAmount) FROM OrderEntity o WHERE o.status = 'DELIVERED' AND o.deletedAt IS NULL AND (:branchId IS NULL OR o.branch.id = :branchId) AND (:startDate IS NULL OR o.createdAt >= :startDate) AND (:endDate IS NULL OR o.createdAt <= :endDate)")
    BigDecimal calculateTotalRevenue(@Param("startDate") java.time.LocalDateTime startDate, @Param("endDate") java.time.LocalDateTime endDate, @Param("branchId") String branchId);

    @Query("SELECT COUNT(o) FROM OrderEntity o WHERE o.status = 'CANCELLED' AND o.deletedAt IS NULL AND (:branchId IS NULL OR o.branch.id = :branchId) AND (:startDate IS NULL OR o.createdAt >= :startDate) AND (:endDate IS NULL OR o.createdAt <= :endDate)")
    Long countReturnedOrders(@Param("startDate") java.time.LocalDateTime startDate, @Param("endDate") java.time.LocalDateTime endDate, @Param("branchId") String branchId);

    @Query("SELECT SUM(d.quantity) FROM OrderEntity o JOIN o.details d WHERE o.status = 'DELIVERED' AND o.deletedAt IS NULL AND (:branchId IS NULL OR o.branch.id = :branchId) AND (:startDate IS NULL OR o.createdAt >= :startDate) AND (:endDate IS NULL OR o.createdAt <= :endDate)")
    Long calculateTotalSoldItems(@Param("startDate") java.time.LocalDateTime startDate, @Param("endDate") java.time.LocalDateTime endDate, @Param("branchId") String branchId);

    @Query("SELECT d.variant.id, d.variant.sku, p.name, d.variant.colorScheme, SUM(d.quantity) as totalQty FROM OrderEntity o JOIN o.details d JOIN d.variant.product p WHERE o.status = 'DELIVERED' AND o.deletedAt IS NULL AND (:branchId IS NULL OR o.branch.id = :branchId) AND (:startDate IS NULL OR o.createdAt >= :startDate) AND (:endDate IS NULL OR o.createdAt <= :endDate) GROUP BY d.variant.id, d.variant.sku, p.name, d.variant.colorScheme ORDER BY totalQty DESC")
    Page<Object[]> findTopSellingVariants(@Param("startDate") java.time.LocalDateTime startDate, @Param("endDate") java.time.LocalDateTime endDate, @Param("branchId") String branchId, Pageable pageable);

    @Query("SELECT u.id, u.fullName, u.email, u.phoneNumber, COUNT(o), SUM(o.totalAmount) as totalSpent FROM OrderEntity o JOIN o.user u WHERE o.status = 'DELIVERED' AND o.deletedAt IS NULL AND (:branchId IS NULL OR o.branch.id = :branchId) AND (:startDate IS NULL OR o.createdAt >= :startDate) AND (:endDate IS NULL OR o.createdAt <= :endDate) GROUP BY u.id, u.fullName, u.email, u.phoneNumber ORDER BY totalSpent DESC")
    Page<Object[]> findTopCustomers(@Param("startDate") java.time.LocalDateTime startDate, @Param("endDate") java.time.LocalDateTime endDate, @Param("branchId") String branchId, Pageable pageable);

    @Query(value = """
            SELECT revenue.total_revenue, costs.total_cost
            FROM (
                SELECT COALESCE(SUM(o.total_amount), 0) AS total_revenue
                FROM orders o
                WHERE o.status = 'DELIVERED'
                  AND o.deleted_at IS NULL
                  AND (:branchId IS NULL OR o.branch_id = :branchId)
                  AND o.created_at >= :startDate
                  AND o.created_at < :endDate
            ) revenue
            CROSS JOIN (
                SELECT COALESCE(SUM(od.quantity * COALESCE((SELECT MAX(itd.unit_price) FROM import_ticket_details itd WHERE itd.variant_id = pv.id), 0)), 0) AS total_cost
                FROM orders o
                INNER JOIN order_details od
                        ON od.order_id = o.id
                       AND od.deleted_at IS NULL
                INNER JOIN product_variants pv
                        ON pv.id = od.variant_id
                WHERE o.status = 'DELIVERED'
                  AND o.deleted_at IS NULL
                  AND (:branchId IS NULL OR o.branch_id = :branchId)
                  AND o.created_at >= :startDate
                  AND o.created_at < :endDate
            ) costs
            """, nativeQuery = true)
    //tính lời lỗ
    List<Object[]> calculateProfitAndLoss(
            @Param("startDate") java.time.LocalDateTime startDate,
            @Param("endDate") java.time.LocalDateTime endDate,
            @Param("branchId") String branchId
    );

    @Query(value = """
            SELECT monthly.month_number,
                   SUM(monthly.revenue) AS revenue,
                   SUM(monthly.cost_of_goods) AS cost_of_goods
            FROM (
                SELECT MONTH(o.created_at) AS month_number,
                       SUM(o.total_amount) AS revenue,
                       0 AS cost_of_goods
                FROM orders o
                WHERE o.status = 'DELIVERED'
                  AND o.deleted_at IS NULL
                  AND (:branchId IS NULL OR o.branch_id = :branchId)
                  AND o.created_at >= :startDate
                  AND o.created_at < :endDate
                GROUP BY MONTH(o.created_at)

                UNION ALL

                SELECT MONTH(o.created_at) AS month_number,
                       0 AS revenue,
                       SUM(od.quantity * COALESCE((SELECT MAX(itd.unit_price) FROM import_ticket_details itd WHERE itd.variant_id = pv.id), 0)) AS cost_of_goods
                FROM orders o
                INNER JOIN order_details od
                        ON od.order_id = o.id
                       AND od.deleted_at IS NULL
                INNER JOIN product_variants pv
                        ON pv.id = od.variant_id
                WHERE o.status = 'DELIVERED'
                  AND o.deleted_at IS NULL
                  AND (:branchId IS NULL OR o.branch_id = :branchId)
                  AND o.created_at >= :startDate
                  AND o.created_at < :endDate
                GROUP BY MONTH(o.created_at)
            ) monthly
            GROUP BY monthly.month_number
            ORDER BY monthly.month_number
            """, nativeQuery = true)
    //lời lỗ theo tháng
    List<Object[]> calculateMonthlyProfitAndLoss(
            @Param("startDate") java.time.LocalDateTime startDate,
            @Param("endDate") java.time.LocalDateTime endDate,
            @Param("branchId") String branchId
    );

    @Query(value = """
            SELECT p.name AS product_name,
                   v.sku,
                   v.image_url,
                   SUM(d.quantity) AS total_quantity,
                   SUM(d.price_at_purchase * d.quantity) AS total_revenue,
                   SUM((d.price_at_purchase - COALESCE((SELECT MAX(itd.unit_price) FROM import_ticket_details itd WHERE itd.variant_id = v.id), 0)) * d.quantity) AS total_profit
            FROM orders o
            JOIN order_details d ON d.order_id = o.id
            JOIN product_variants v ON v.id = d.variant_id
            JOIN products p ON p.id = v.product_id
            WHERE o.status = 'DELIVERED'
              AND o.deleted_at IS NULL
              AND d.deleted_at IS NULL
              AND (:branchId IS NULL OR o.branch_id = :branchId)
              AND (:startDate IS NULL OR o.created_at >= :startDate)
              AND (:endDate IS NULL OR o.created_at <= :endDate)
            GROUP BY p.id, p.name, v.id, v.sku, v.image_url
            ORDER BY SUM((d.price_at_purchase - COALESCE((SELECT MAX(itd.unit_price) FROM import_ticket_details itd WHERE itd.variant_id = v.id), 0)) * d.quantity) DESC
            """, nativeQuery = true)
    //tìm sản phẩm được bán nhiều nhất
    List<Object[]> findProductPerformance(
            @Param("startDate") java.time.LocalDateTime startDate,
            @Param("endDate") java.time.LocalDateTime endDate,
            @Param("branchId") String branchId
    );

    @Modifying(clearAutomatically = true)
    @Query("UPDATE OrderEntity o SET o.deletedAt = CURRENT_TIMESTAMP WHERE o.id = :id")
    void softDeleteById(@Param("id") String id);
}
