package com.stu.edu.vn.Backend.domain.repository;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.model.Order;

import java.util.Optional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface OrderRepository {

    PageResult<Order> searchOrders(String branchId, String status, String customerName, int page, int size);
    
    PageResult<Order> searchOrdersAdvanced(String branchId, String status, String customerName, String sortDirection, int page, int size);

    PageResult<Order> findByUserId(String userId, int page, int size);

    Optional<Order> findById(String id);

    Optional<Order> findByIdWithLock(String id);

    BigDecimal sumDeliveredAmountByUserId(String userId);

    BigDecimal calculateTotalRevenue(LocalDateTime startDate, LocalDateTime endDate, String branchId);

    long calculateTotalSoldItems(LocalDateTime startDate, LocalDateTime endDate, String branchId);

    long countReturnedOrders(LocalDateTime startDate, LocalDateTime endDate, String branchId);

    List<TopProductStatistic> findTopSellingVariants(
            LocalDateTime startDate,
            LocalDateTime endDate,
            String branchId,
            int limit
    );

    List<TopCustomerStatistic> findTopCustomers(
            LocalDateTime startDate,
            LocalDateTime endDate,
            String branchId,
            int limit
    );

    ProfitLossStatistic calculateProfitAndLoss(
            LocalDateTime startDate,
            LocalDateTime endDate,
            String branchId
    );

    List<MonthlyProfitLossStatistic> calculateMonthlyProfitAndLoss(
            LocalDateTime startDate,
            LocalDateTime endDate,
            String branchId
    );

    List<ProductPerformanceStatistic> findProductPerformance(
            LocalDateTime startDate,
            LocalDateTime endDate,
            String branchId
    );

    Order save(Order order);

    void softDeleteById(String id);

    record TopProductStatistic(
            String variantId,
            String sku,
            String productName,
            String colorScheme,
            long totalQuantity
    ) {
    }

    record TopCustomerStatistic(
            String userId,
            String fullName,
            String email,
            String phoneNumber,
            long orderCount,
            BigDecimal totalSpent
    ) {
    }

    record ProfitLossStatistic(BigDecimal revenue, BigDecimal costOfGoods) {
    }

    record MonthlyProfitLossStatistic(int month, BigDecimal revenue, BigDecimal costOfGoods) {
    }

    record ProductPerformanceStatistic(
            String productName,
            String sku,
            String imageUrl,
            long totalQuantity,
            BigDecimal revenue,
            BigDecimal profit
    ) {
    }
}
