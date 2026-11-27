package com.stu.edu.vn.Backend.application.services.report;

import com.stu.edu.vn.Backend.domain.repository.OrderRepository;
import com.stu.edu.vn.Backend.interfaces.dto.statistic.DashboardMetricsResponse;
import com.stu.edu.vn.Backend.interfaces.dto.statistic.MonthlyProfitLossDto;
import com.stu.edu.vn.Backend.interfaces.dto.statistic.ProfitLossResponse;
import com.stu.edu.vn.Backend.interfaces.dto.statistic.ProductPerformanceDto;
import com.stu.edu.vn.Backend.interfaces.dto.statistic.TopCustomerDto;
import com.stu.edu.vn.Backend.interfaces.dto.statistic.TopProductDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.Year;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

// Tổng hợp doanh thu, lợi nhuận và hiệu quả sản phẩm cho dashboard.
@Service
@RequiredArgsConstructor
public class StatisticService {

    private final OrderRepository orderRepository;

    // Tính các KPI tổng quan trong khoảng thời gian và chi nhánh yêu cầu.
    public DashboardMetricsResponse getDashboardMetrics(LocalDateTime startDate, LocalDateTime endDate, String branchId) {
        BigDecimal totalRevenue = orderRepository.calculateTotalRevenue(startDate, endDate, branchId);
        long totalSoldItems = orderRepository.calculateTotalSoldItems(startDate, endDate, branchId);
        long totalReturnedOrders = orderRepository.countReturnedOrders(startDate, endDate, branchId);

        // Top 10 sản phẩm bán chạy nhất
        List<TopProductDto> topProducts = orderRepository
                .findTopSellingVariants(startDate, endDate, branchId, 10).stream()
                .map(item -> new TopProductDto(
                        item.variantId(),
                        item.sku(),
                        item.productName(),
                        item.colorScheme(),
                        item.totalQuantity()
                ))
                .collect(Collectors.toList());

        // Top 10 khách hàng mua nhiều nhất
        List<TopCustomerDto> topCustomers = orderRepository
                .findTopCustomers(startDate, endDate, branchId, 10).stream()
                .map(item -> new TopCustomerDto(
                        item.userId(),
                        item.fullName(),
                        item.email(),
                        item.phoneNumber(),
                        item.orderCount(),
                        item.totalSpent()
                ))
                .collect(Collectors.toList());

        return new DashboardMetricsResponse(totalRevenue, totalSoldItems, totalReturnedOrders, topProducts, topCustomers);
    }

    @Transactional(readOnly = true)
    // Tổng hợp doanh thu, giá vốn và lợi nhuận theo 12 tháng của năm.
    public ProfitLossResponse getProfitLossReport(Integer requestedYear, String branchId) {
        int year = requestedYear != null ? requestedYear : Year.now().getValue();
        YearMonth currentMonth = YearMonth.now();
        LocalDateTime currentMonthStart = currentMonth.atDay(1).atStartOfDay();
        LocalDateTime nextMonthStart = currentMonth.plusMonths(1).atDay(1).atStartOfDay();

        OrderRepository.ProfitLossStatistic currentMonthResult = orderRepository.calculateProfitAndLoss(
                currentMonthStart,
                nextMonthStart,
                branchId
        );
        BigDecimal currentMonthRevenue = currentMonthResult.revenue();
        BigDecimal currentMonthCost = currentMonthResult.costOfGoods();
        BigDecimal currentMonthProfit = currentMonthRevenue.subtract(currentMonthCost);
        BigDecimal grossMarginPercent = calculateMargin(
                currentMonthProfit,
                currentMonthRevenue
        );

        LocalDateTime yearStart = Year.of(year).atDay(1).atStartOfDay();
        LocalDateTime nextYearStart = Year.of(year + 1).atDay(1).atStartOfDay();
        Map<Integer, OrderRepository.MonthlyProfitLossStatistic> monthlyRows = new HashMap<>();
        for (OrderRepository.MonthlyProfitLossStatistic row : orderRepository.calculateMonthlyProfitAndLoss(
                yearStart,
                nextYearStart,
                branchId
        )) {
            monthlyRows.put(row.month(), row);
        }

        List<MonthlyProfitLossDto> monthlyData =
                java.util.stream.IntStream.rangeClosed(1, 12)
                        .mapToObj(month -> {
                            OrderRepository.MonthlyProfitLossStatistic row = monthlyRows.get(month);
                            BigDecimal revenue = row != null ? row.revenue() : BigDecimal.ZERO;
                            BigDecimal cost = row != null ? row.costOfGoods() : BigDecimal.ZERO;
                            return new MonthlyProfitLossDto(
                                    month,
                                    "Tháng " + month,
                                    revenue,
                                    cost,
                                    revenue.subtract(cost)
                            );
                        })
                        .toList();

        return new ProfitLossResponse(
                year,
                currentMonthRevenue,
                currentMonthCost,
                currentMonthProfit,
                grossMarginPercent,
                monthlyData
        );
    }

    @Transactional(readOnly = true)
    // Xếp hạng hiệu quả kinh doanh từng biến thể sản phẩm.
    public List<ProductPerformanceDto> getProductPerformance(
            LocalDateTime startDate,
            LocalDateTime endDate,
            String branchId) {
        return orderRepository.findProductPerformance(startDate, endDate, branchId).stream()
                .map(item -> new ProductPerformanceDto(
                item.productName(),
                item.sku(),
                item.imageUrl(),
                item.totalQuantity(),
                item.revenue(),
                item.profit()
        )).collect(Collectors.toList());
    }

    // Tính biên lợi nhuận phần trăm trên doanh thu.
    private BigDecimal calculateMargin(BigDecimal profit, BigDecimal revenue) {
        if (revenue.signum() == 0) {
            return BigDecimal.ZERO;
        }
        return profit.multiply(BigDecimal.valueOf(100))
                .divide(revenue, 2, RoundingMode.HALF_UP);
    }
}
