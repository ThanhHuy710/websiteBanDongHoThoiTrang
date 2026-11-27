package com.stu.edu.vn.Backend.application.services.inventory;

import com.stu.edu.vn.Backend.domain.model.Branch;
import com.stu.edu.vn.Backend.domain.repository.DeliveryLeadTimeProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.OptionalLong;

// Xếp hạng chi nhánh gần nhất theo Haversine và thời gian giao GHN.
@Service
@RequiredArgsConstructor
public class BranchDeliverySelectionService {

    private static final int MAX_GHN_CANDIDATES = 3;

    private final DeliveryLeadTimeProvider deliveryLeadTimeProvider;

    // Chọn các ứng viên gần nhất rồi ưu tiên thời gian giao nhanh hơn.
    public List<RankedBranch> rankTopCandidates(
            List<Branch> haversineOrderedBranches,
            Integer destinationDistrictId,
            String destinationWardCode) {
        if (haversineOrderedBranches == null || haversineOrderedBranches.isEmpty()) {
            return List.of();
        }

        List<RankedBranch> ranked = new ArrayList<>();
        haversineOrderedBranches.stream()
                .limit(MAX_GHN_CANDIDATES)
                .forEach(branch -> {
                    OptionalLong leadTime = deliveryLeadTimeProvider.estimateLeadTime(
                            branch, destinationDistrictId, destinationWardCode);
                    ranked.add(new RankedBranch(branch, leadTime.isPresent() ? leadTime.getAsLong() : null));
                });

        boolean hasGhnResult = ranked.stream().anyMatch(item -> item.leadTime() != null);
        if (hasGhnResult) {
            ranked.sort(Comparator.comparing(
                    RankedBranch::leadTime,
                    Comparator.nullsLast(Long::compareTo)));
        }
        return ranked;
    }

    // Lưu chi nhánh cùng thời gian giao dự kiến để sắp xếp.
    public record RankedBranch(Branch branch, Long leadTime) {
    }
}
