package com.stu.edu.vn.Backend.interfaces.rest;

import com.stu.edu.vn.Backend.application.services.report.StatisticService;
import com.stu.edu.vn.Backend.interfaces.dto.ApiResponse;
import com.stu.edu.vn.Backend.interfaces.dto.statistic.DashboardMetricsResponse;
import com.stu.edu.vn.Backend.interfaces.dto.statistic.ProfitLossResponse;
import com.stu.edu.vn.Backend.interfaces.dto.statistic.ProductPerformanceDto;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.List;

@RestController
@RequestMapping("/v1/statistics")
@RequiredArgsConstructor
public class StatisticController {

    private final StatisticService statisticService;

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<DashboardMetricsResponse>> getDashboardMetrics(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) String branchId
    ) {
        LocalDateTime parsedStart = parseDateSafely(startDate);
        LocalDateTime parsedEnd = parseDateSafely(endDate);

        if ("default".equals(branchId)) {
            branchId = null; // default mang nghĩa là không giới hạn chi nhánh (admin)
        }
        
        DashboardMetricsResponse metrics = statisticService.getDashboardMetrics(parsedStart, parsedEnd, branchId);
        return ResponseEntity.ok(ApiResponse.success("Lấy dữ liệu thống kê thành công", metrics));
    }

    @GetMapping("/profit-loss")
    public ResponseEntity<ApiResponse<ProfitLossResponse>> getProfitLossReport(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) String branchId
    ) {
        if ("default".equals(branchId)) {
            branchId = null;
        }
        ProfitLossResponse report =
                statisticService.getProfitLossReport(year, branchId);
        return ResponseEntity.ok(ApiResponse.success(
                "Lấy báo cáo lợi nhuận gộp thành công",
                report
        ));
    }

    @GetMapping("/product-performance")
    public ResponseEntity<ApiResponse<List<ProductPerformanceDto>>> getProductPerformance(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) String branchId
    ) {
        if ("default".equals(branchId)) {
            branchId = null;
        }
        List<ProductPerformanceDto> products =
                statisticService.getProductPerformance(
                        parseDateSafely(startDate),
                        parseDateSafely(endDate),
                        branchId
                );
        return ResponseEntity.ok(ApiResponse.success(
                "Lấy thống kê hiệu quả sản phẩm thành công",
                products
        ));
    }

    LocalDateTime parseDateSafely(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return null;
        }
        String cleanStr = dateStr.trim();

        try {
            return OffsetDateTime.parse(cleanStr)
                    .atZoneSameInstant(ZoneId.systemDefault())
                    .toLocalDateTime();
        } catch (DateTimeParseException ignored) {
            return LocalDateTime.parse(cleanStr);
        }
    }
}
