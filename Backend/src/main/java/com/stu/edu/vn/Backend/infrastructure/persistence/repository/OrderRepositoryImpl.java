package com.stu.edu.vn.Backend.infrastructure.persistence.repository;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.model.Order;
import com.stu.edu.vn.Backend.domain.repository.OrderRepository;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.OrderDetailEntity;
import com.stu.edu.vn.Backend.infrastructure.persistence.entity.OrderEntity;
import com.stu.edu.vn.Backend.infrastructure.persistence.mapper.OrderEntityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityManager;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderRepositoryImpl implements OrderRepository {

    private final OrderJpaRepository orderJpaRepository;
    private final OrderDetailJpaRepository orderDetailJpaRepository;
    private final OrderEntityMapper orderMapper;
    private final EntityManager entityManager;

    @Override
    public PageResult<Order> searchOrders(String branchId, String status, String customerName, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<OrderEntity> entityPage = orderJpaRepository.searchOrders(branchId, status, customerName, pageable);

        return new PageResult<>(
                orderMapper.listEntityToDomain(entityPage.getContent()),
                entityPage.getNumber(),
                entityPage.getTotalPages(),
                entityPage.getTotalElements()
        );
    }

    @Override
    public PageResult<Order> searchOrdersAdvanced(String branchId, String status, String customerName, String sortDirection, int page, int size) {
        Sort.Direction direction = "asc".equalsIgnoreCase(sortDirection) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, "createdAt"));
        Page<OrderEntity> entityPage = orderJpaRepository.searchOrdersAdvanced(branchId, status, customerName, pageable);

        return new PageResult<>(
                orderMapper.listEntityToDomain(entityPage.getContent()),
                entityPage.getNumber(),
                entityPage.getTotalPages(),
                entityPage.getTotalElements()
        );
    }

    @Override
    public PageResult<Order> findByUserId(String userId, int page, int size) {
        // Sắp xếp trước khi phân trang để page 0 luôn chứa các đơn mới nhất.
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(
                        Sort.Order.desc("createdAt"),
                        Sort.Order.desc("id")
                )
        );
        Page<OrderEntity> entityPage = orderJpaRepository.findByUserIdAndDeletedAtIsNull(userId, pageable);

        return new PageResult<>(
                orderMapper.listEntityToDomain(entityPage.getContent()),
                entityPage.getNumber(),
                entityPage.getTotalPages(),
                entityPage.getTotalElements()
        );
    }

    @Override
    public Optional<Order> findById(String id) {
        return orderJpaRepository.findByIdAndDeletedAtIsNull(id)
                .map(orderMapper::entityToDomain);
    }

    @Override
    public Optional<Order> findByIdWithLock(String id) {
        return orderJpaRepository.findByIdWithLock(id)
                .map(orderMapper::entityToDomain);
    }

    @Override
    public java.math.BigDecimal sumDeliveredAmountByUserId(String userId) {
        java.math.BigDecimal total = orderJpaRepository.sumDeliveredAmountByUserId(userId);
        return total != null ? total : java.math.BigDecimal.ZERO;
    }

    @Override
    public BigDecimal calculateTotalRevenue(LocalDateTime startDate, LocalDateTime endDate, String branchId) {
        BigDecimal revenue = orderJpaRepository.calculateTotalRevenue(startDate, endDate, branchId);
        return revenue != null ? revenue : BigDecimal.ZERO;
    }

    @Override
    public long calculateTotalSoldItems(LocalDateTime startDate, LocalDateTime endDate, String branchId) {
        Long total = orderJpaRepository.calculateTotalSoldItems(startDate, endDate, branchId);
        return total != null ? total : 0L;
    }

    @Override
    public long countReturnedOrders(LocalDateTime startDate, LocalDateTime endDate, String branchId) {
        Long total = orderJpaRepository.countReturnedOrders(startDate, endDate, branchId);
        return total != null ? total : 0L;
    }

    @Override
    public List<TopProductStatistic> findTopSellingVariants(
            LocalDateTime startDate,
            LocalDateTime endDate,
            String branchId,
            int limit) {
        return orderJpaRepository.findTopSellingVariants(
                        startDate,
                        endDate,
                        branchId,
                        PageRequest.of(0, limit)
                ).getContent().stream()
                .map(row -> new TopProductStatistic(
                        (String) row[0],
                        (String) row[1],
                        (String) row[2],
                        (String) row[3],
                        ((Number) row[4]).longValue()
                ))
                .toList();
    }

    @Override
    public List<TopCustomerStatistic> findTopCustomers(
            LocalDateTime startDate,
            LocalDateTime endDate,
            String branchId,
            int limit) {
        return orderJpaRepository.findTopCustomers(
                        startDate,
                        endDate,
                        branchId,
                        PageRequest.of(0, limit)
                ).getContent().stream()
                .map(row -> new TopCustomerStatistic(
                        (String) row[0],
                        (String) row[1],
                        (String) row[2],
                        (String) row[3],
                        ((Number) row[4]).longValue(),
                        decimalValue(row[5])
                ))
                .toList();
    }

    @Override
    public ProfitLossStatistic calculateProfitAndLoss(
            LocalDateTime startDate,
            LocalDateTime endDate,
            String branchId) {
        List<Object[]> rows = orderJpaRepository.calculateProfitAndLoss(startDate, endDate, branchId);
        Object[] row = rows.isEmpty() ? null : rows.getFirst();
        return new ProfitLossStatistic(valueAt(row, 0), valueAt(row, 1));
    }

    @Override
    public List<MonthlyProfitLossStatistic> calculateMonthlyProfitAndLoss(
            LocalDateTime startDate,
            LocalDateTime endDate,
            String branchId) {
        return orderJpaRepository.calculateMonthlyProfitAndLoss(startDate, endDate, branchId).stream()
                .map(row -> new MonthlyProfitLossStatistic(
                        ((Number) row[0]).intValue(),
                        valueAt(row, 1),
                        valueAt(row, 2)
                ))
                .toList();
    }

    @Override
    public List<ProductPerformanceStatistic> findProductPerformance(
            LocalDateTime startDate,
            LocalDateTime endDate,
            String branchId) {
        return orderJpaRepository.findProductPerformance(startDate, endDate, branchId).stream()
                .map(row -> new ProductPerformanceStatistic(
                        (String) row[0],
                        (String) row[1],
                        (String) row[2],
                        ((Number) row[3]).longValue(),
                        valueAt(row, 4),
                        valueAt(row, 5)
                ))
                .toList();
    }

    @Override
    @Transactional
    public Order save(Order order) {
        OrderEntity entity = orderMapper.domainToEntity(order);
        // Replace nested mapper output with managed references.
        if (entity.getUser() != null && entity.getUser().getId() != null) {
            entity.setUser(entityManager.getReference(
                    com.stu.edu.vn.Backend.infrastructure.persistence.entity.UserEntity.class,
                    entity.getUser().getId()
            ));
        }
        if (entity.getPaymentMethod() != null && entity.getPaymentMethod().getId() != null) {
            entity.setPaymentMethod(entityManager.getReference(
                    com.stu.edu.vn.Backend.infrastructure.persistence.entity.PaymentMethodEntity.class,
                    entity.getPaymentMethod().getId()
            ));
        }
        if (entity.getBranch() != null && entity.getBranch().getId() != null) {
            entity.setBranch(entityManager.getReference(
                    com.stu.edu.vn.Backend.infrastructure.persistence.entity.BranchEntity.class,
                    entity.getBranch().getId()
            ));
        }

        // MapStruct không tự động gán tham chiếu ngược từ Con về Cha (OneToMany)
        // Nên phải lặp qua từng Child để gán Parent thủ công, giúp JPA lưu được khóa ngoại order_id
        if (entity.getDetails() != null) {
            for (OrderDetailEntity detail : entity.getDetails()) {
                if (detail.getVariant() != null && detail.getVariant().getId() != null) {
                    detail.setVariant(entityManager.getReference(
                            com.stu.edu.vn.Backend.infrastructure.persistence.entity.ProductVariantEntity.class,
                            detail.getVariant().getId()
                    ));
                }
                if (detail.getPhysicalSerial() != null && detail.getPhysicalSerial().getId() != null) {
                    detail.setPhysicalSerial(entityManager.getReference(
                            com.stu.edu.vn.Backend.infrastructure.persistence.entity.InventorySerialEntity.class,
                            detail.getPhysicalSerial().getId()
                    ));
                }
                detail.setOrder(entity); // Gán cha cho con
            }
        }
        OrderEntity savedEntity = orderJpaRepository.save(entity);
        return orderMapper.entityToDomain(savedEntity);
    }

    @Override
    @Transactional
    public void softDeleteById(String id) {
        orderJpaRepository.softDeleteById(id);
    }

    private BigDecimal valueAt(Object[] row, int index) {
        if (row == null || row.length <= index) {
            return BigDecimal.ZERO;
        }
        return decimalValue(row[index]);
    }

    private BigDecimal decimalValue(Object value) {
        return value == null ? BigDecimal.ZERO : new BigDecimal(value.toString());
    }
}
