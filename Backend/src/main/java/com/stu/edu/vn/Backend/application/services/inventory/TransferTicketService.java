package com.stu.edu.vn.Backend.application.services.inventory;

import com.stu.edu.vn.Backend.interfaces.dto.transferticket.CreateTransferTicketRequest;
import com.stu.edu.vn.Backend.interfaces.dto.transferticket.BranchStockDTO;
import com.stu.edu.vn.Backend.interfaces.dto.transferticket.TransferTicketResponse;
import com.stu.edu.vn.Backend.interfaces.mapper.TransferTicketMapper;
import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;
import com.stu.edu.vn.Backend.domain.model.Branch;
import com.stu.edu.vn.Backend.domain.model.InventorySerial;
import com.stu.edu.vn.Backend.domain.model.InventorySerialStatus;
import com.stu.edu.vn.Backend.domain.model.ProductVariant;
import com.stu.edu.vn.Backend.domain.model.TransferTicket;
import com.stu.edu.vn.Backend.domain.model.TransferSerialDetail;
import com.stu.edu.vn.Backend.domain.model.TransferStatus;
import com.stu.edu.vn.Backend.domain.model.Warehouse;
import com.stu.edu.vn.Backend.domain.repository.BranchRepository;
import com.stu.edu.vn.Backend.domain.repository.InventorySerialRepository;
import com.stu.edu.vn.Backend.domain.repository.ProductVariantRepository;
import com.stu.edu.vn.Backend.domain.repository.ShippingFeeProvider;
import com.stu.edu.vn.Backend.domain.repository.TransferTicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.OptionalLong;
import java.util.stream.Collectors;

// Điều phối tra cứu tồn kho và luân chuyển serial giữa các chi nhánh.
@Service
@RequiredArgsConstructor
public class TransferTicketService {

    private final TransferTicketRepository transferRepository;
    private final InventorySerialRepository inventorySerialRepository;
    private final BranchRepository branchRepository;
    private final ProductVariantRepository productVariantRepository;
    private final TransferTicketMapper transferTicketMapper;
    private final BranchDeliverySelectionService branchDeliverySelectionService;
    private final ShippingFeeProvider shippingFeeProvider;

    @Transactional(readOnly = true)
    // Tìm chi nhánh có tồn kho SKU và xếp hạng phương án luân chuyển.
    public List<BranchStockDTO> checkStockBySku(String sku, String currentBranchId) {
        ProductVariant variant = productVariantRepository.findBySku(sku)
                .orElseThrow(() -> validationError("Không tìm thấy biến thể với SKU: " + sku));

        Map<String, Long> stockByWarehouse = inventorySerialRepository.countStockGroupedByWarehouse(
                variant.getId(), InventorySerialStatus.IN_STOCK);

        List<BranchStockDTO> result = new ArrayList<>();
        Branch currentBranch = currentBranchId != null
                ? branchRepository.findById(currentBranchId).orElse(null)
                : null;

        // Tổng hợp số lượng khả dụng của SKU theo từng kho nguồn.
        for (Map.Entry<String, Long> entry : stockByWarehouse.entrySet()) {
            String warehouseId = entry.getKey();
            long count = entry.getValue();

            String branchId = warehouseId; // Fallback
            String branchName = "Unknown Branch";
            Branch branchEntity = null;
            if (warehouseId != null) {
                var branchOpt = branchRepository.findByWarehouseId(warehouseId);
                if (branchOpt.isPresent()) {
                    branchEntity = branchOpt.get();
                    branchName = branchEntity.getName();
                    branchId = branchEntity.getId();
                } else {
                    branchName = "Chi nhánh không tồn tại";
                }
            }

            // Lọc bỏ chi nhánh hiện tại của người đang tìm kiếm
            if (currentBranchId != null && currentBranchId.equals(branchId)) {
                continue;
            }

            BranchStockDTO dto = new BranchStockDTO(branchId, branchName, count);

            // Tính toán Haversine distance nếu có tọa độ của 2 bên
            if (currentBranch != null && branchEntity != null 
                    && currentBranch.getLat() != null && currentBranch.getLng() != null
                    && branchEntity.getLat() != null && branchEntity.getLng() != null) {
                double distance = calculateHaversine(
                        currentBranch.getLat(), currentBranch.getLng(),
                        branchEntity.getLat(), branchEntity.getLng());
                dto.setDistance(distance);
            }
            result.add(dto);
        }

        // Bước 1: Sắp xếp Haversine và giới hạn Top 3 trước mọi lời gọi GHN.
        result.sort(Comparator.comparing(
                BranchStockDTO::getDistance,
                Comparator.nullsLast(Double::compareTo)));
        List<BranchStockDTO> top3 = result.stream().limit(3).collect(Collectors.toList());
        if (currentBranch == null) {
            return top3;
        }

        List<Branch> haversineOrderedBranches = top3.stream()
                .map(item -> branchRepository.findById(item.getBranchId()).orElse(null))
                .filter(java.util.Objects::nonNull)
                .toList();

        Map<String, BranchStockDTO> stockByBranchId = top3.stream()
                .collect(Collectors.toMap(BranchStockDTO::getBranchId, item -> item));

        // Bước 2: Chỉ lấy lead time và phí GHN cho tối đa ba kho nguồn đã chọn.
        return branchDeliverySelectionService.rankTopCandidates(
                        haversineOrderedBranches,
                        currentBranch.getFromDistrictId(),
                        currentBranch.getFromWardCode())
                .stream()
                .map(ranked -> {
                    BranchStockDTO dto = stockByBranchId.get(ranked.branch().getId());
                    if (ranked.leadTime() != null) {
                        dto.setLeadTime(ranked.leadTime());
                    }
                    OptionalLong estimatedFee = shippingFeeProvider.estimateShippingFee(
                            ranked.branch(),
                            currentBranch.getFromDistrictId(),
                            currentBranch.getFromWardCode());
                    dto.setShippingFee(estimatedFee.isPresent()
                            ? estimatedFee.getAsLong()
                            : null);
                    return dto;
                })
                .toList();
    }

    // Tính khoảng cách đường chim bay giữa hai tọa độ.
    private double calculateHaversine(double lat1, double lon1, double lat2, double lon2) {
        double R = 6371; // Bán kính trái đất (km)
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }


    @Transactional(readOnly = true)
    // Lấy serial còn trong kho của một SKU tại chi nhánh nguồn.
    public List<String> getAvailableSerials(String sku, String branchId) {
        String warehouseId = branchRepository.findById(branchId)
                .map(Branch::getWarehouseId)
                .orElse(branchId);
                
        List<InventorySerial> serials = inventorySerialRepository.findAvailableBySkuAndWarehouse(
                sku, warehouseId, InventorySerialStatus.IN_STOCK);
                
        return serials.stream()
                .map(InventorySerial::getSerialNumber)
                .collect(Collectors.toList());
    }


    @Transactional
    // Tạo phiếu luân chuyển và khóa các serial được chọn ở trạng thái chờ.
    public TransferTicketResponse createTransfer(CreateTransferTicketRequest request, String toBranchId, String adminId) {
        // Không cho luân chuyển hàng về chính chi nhánh nguồn.
        if (request.getSourceWarehouseId().equals(toBranchId)) {
            throw validationError("Kho gửi và kho nhận không được trùng nhau");
        }

        // Lấy warehouseId thực tế từ Branch
        Branch fromBranch = branchRepository.findById(request.getSourceWarehouseId())
                .orElseThrow(() -> validationError("Không tìm thấy chi nhánh gửi"));
        Branch toBranch = branchRepository.findById(toBranchId)
                .orElseThrow(() -> validationError("Không tìm thấy chi nhánh nhận"));

        String sourceWarehouseId = fromBranch.getWarehouseId();
        String destinationWarehouseId = toBranch.getWarehouseId();

        // Tìm các Serial thực tế
        // Khóa các serial để hai phiếu không thể giữ cùng một sản phẩm vật lý.
        List<InventorySerial> serials = inventorySerialRepository.findAllBySerialNumbersWithLock(
                request.getSerialIds()
        );
        
        // Bảo đảm toàn bộ serial được yêu cầu đều tồn tại.
        if (serials.size() != request.getSerialIds().size()) {
            throw validationError("Một số mã Serial không tồn tại hoặc đã bị xóa");
        }
        
        // Kiểm tra từng serial thuộc kho nguồn và còn sẵn sàng.
        for (InventorySerial serial : serials) {
            // Serial trong DB đang trỏ về warehouseId
            if (!serial.getWarehouseId().equals(sourceWarehouseId)) {
                throw validationError("Serial " + serial.getSerialNumber() + " không nằm ở kho gửi");
            }
            if (serial.getLifeCycleStatus() != InventorySerialStatus.IN_STOCK) {
                throw validationError("Serial " + serial.getSerialNumber() + " không ở trạng thái IN_STOCK");
            }
        }
        
        // Khóa Serial (đổi thành IN_TRANSIT)
        // Khóa serial cho phiếu để tránh được chọn đồng thời.
        for (InventorySerial serial : serials) {
            serial.setLifeCycleStatus(InventorySerialStatus.IN_TRANSIT);
        }
        inventorySerialRepository.saveAll(serials);
        
        // Tạo phiếu luân chuyển
        TransferTicket transfer = new TransferTicket();
        // transferCode được generate tự động từ id trong getter
        Warehouse sWh = new Warehouse(); sWh.setId(sourceWarehouseId); transfer.setSourceWarehouse(sWh);
        Warehouse dWh = new Warehouse(); dWh.setId(destinationWarehouseId); transfer.setDestinationWarehouse(dWh);
        transfer.setStatus(TransferStatus.PENDING); // Đưa vào trạng thái chờ duyệt
        transfer.setCreatedBy(adminId);
        transfer.setCreatedAt(LocalDateTime.now());
        
        List<TransferSerialDetail> details = serials.stream().map(serial -> {
            TransferSerialDetail detail = new TransferSerialDetail();
            detail.setTransfer(transfer);
            detail.setSerial(serial);
            return detail;
        }).collect(Collectors.toList());
        
        transfer.setDetails(details);
        
        return transferTicketMapper.domainToResponse(transferRepository.save(transfer));
    }


    @Transactional
    // Duyệt phiếu luân chuyển tại chi nhánh nguồn.
    public void approveTransfer(String transferTicketId, String approvedByBranchId, boolean isAdmin) {
        TransferTicket transfer = transferRepository.findById(transferTicketId)
                .orElseThrow(() -> validationError("Không tìm thấy Phiếu luân chuyển"));
                
        // Chỉ phiếu đang chờ mới được duyệt.
        if (transfer.getStatus() != TransferStatus.PENDING) {
            throw validationError("Phiếu luân chuyển không ở trạng thái chờ duyệt");
        }
        
        if (!isAdmin) {
            Branch confirmBranch = branchRepository.findById(approvedByBranchId)
                    .orElseThrow(() -> validationError("Không tìm thấy chi nhánh của bạn"));
            String confirmWarehouseId = confirmBranch.getWarehouseId();

            if (!transfer.getSourceWarehouseId().equals(confirmWarehouseId)) {
                throw validationError("Chỉ chi nhánh gửi hàng mới có quyền duyệt phiếu xin hàng này");
            }
        }
        
        transfer.setStatus(TransferStatus.APPROVED);
        transferRepository.save(transfer);
    }


    @Transactional
    // Xác nhận xuất kho và chuyển serial sang trạng thái đang vận chuyển.
    public void shipTransfer(String transferTicketId, String shippedByBranchId, boolean isAdmin) {
        TransferTicket transfer = transferRepository.findById(transferTicketId)
                .orElseThrow(() -> validationError("Không tìm thấy Phiếu luân chuyển"));
                
        // Chỉ phiếu đã duyệt mới được xuất khỏi kho nguồn.
        if (transfer.getStatus() != TransferStatus.APPROVED) {
            throw validationError("Phiếu luân chuyển chưa được duyệt hoặc đã vận chuyển");
        }
        
        if (!isAdmin) {
            Branch confirmBranch = branchRepository.findById(shippedByBranchId)
                    .orElseThrow(() -> validationError("Không tìm thấy chi nhánh của bạn"));
            String confirmWarehouseId = confirmBranch.getWarehouseId();

            if (!transfer.getSourceWarehouseId().equals(confirmWarehouseId)) {
                throw validationError("Chỉ chi nhánh gửi hàng mới có quyền chuyển trạng thái vận chuyển");
            }
        }
        
        transfer.setStatus(TransferStatus.IN_TRANSIT);
        transferRepository.save(transfer);
    }

    @Transactional
    // Hủy phiếu chưa xuất hàng và trả toàn bộ serial đã giữ về trạng thái sẵn sàng bán.
    public void cancelTransfer(String transferTicketId, String actorBranchId, boolean isAdmin) {
        TransferTicket transfer = transferRepository.findById(transferTicketId)
                .orElseThrow(() -> validationError("Không tìm thấy Phiếu luân chuyển"));

        // Chỉ phiếu chưa bắt đầu vận chuyển vật lý mới được phép hủy.
        if (transfer.getStatus() != TransferStatus.PENDING
                && transfer.getStatus() != TransferStatus.APPROVED) {
            throw validationError("Chỉ có thể hủy phiếu đang chờ duyệt hoặc đã duyệt nhưng chưa giao hàng");
        }

        // Nhân viên chỉ được hủy phiếu liên quan đến chi nhánh của mình.
        if (!isAdmin) {
            Branch actorBranch = branchRepository.findById(actorBranchId)
                    .orElseThrow(() -> validationError("Không tìm thấy chi nhánh của bạn"));
            String actorWarehouseId = actorBranch.getWarehouseId();
            boolean relatedBranch = actorWarehouseId.equals(transfer.getSourceWarehouseId())
                    || actorWarehouseId.equals(transfer.getDestinationWarehouseId());
            if (!relatedBranch) {
                throw new BusinessException(
                        ErrorCode.UNAUTHORIZED,
                        "Bạn không thuộc chi nhánh gửi hoặc nhận của phiếu luân chuyển này."
                );
            }
        }

        List<String> serialIds = transfer.getDetails().stream()
                .map(TransferSerialDetail::getSerialId)
                .toList();
        List<InventorySerial> serials = inventorySerialRepository.findAllByIdsWithLock(serialIds);
        if (serials.size() != serialIds.size()) {
            throw new BusinessException(ErrorCode.INVENTORY_SERIAL_NOT_FOUND);
        }

        // Chỉ mở khóa các serial vẫn đang được phiếu luân chuyển giữ.
        for (InventorySerial serial : serials) {
            if (serial.getLifeCycleStatus() != InventorySerialStatus.IN_TRANSIT) {
                throw validationError(
                        "Serial " + serial.getSerialNumber()
                                + " không còn ở trạng thái đang luân chuyển"
                );
            }
            serial.setLifeCycleStatus(InventorySerialStatus.IN_STOCK);
        }

        inventorySerialRepository.saveAll(serials);
        transfer.setStatus(TransferStatus.CANCELLED);
        transferRepository.save(transfer);
    }


    @Transactional
    // Xác nhận nhận hàng và chuyển serial về kho đích.
    public void confirmTransfer(String transferTicketId, String confirmedByBranchId, boolean isAdmin) {
        TransferTicket transfer = transferRepository.findById(transferTicketId)
                .orElseThrow(() -> validationError("Không tìm thấy Phiếu luân chuyển"));
                
        // Chỉ phiếu đang vận chuyển mới được xác nhận nhập kho đích.
        if (transfer.getStatus() != TransferStatus.IN_TRANSIT) {
            throw validationError("Phiếu luân chuyển không ở trạng thái đang vận chuyển");
        }
        
        // Xác định warehouseId đích (kho nhận hàng) trực tiếp từ phiếu
        String destinationWarehouseId = transfer.getDestinationWarehouseId();

        if (!isAdmin) {
            Branch confirmBranch = branchRepository.findById(confirmedByBranchId)
                    .orElseThrow(() -> validationError("Không tìm thấy chi nhánh của bạn"));
            String confirmWarehouseId = confirmBranch.getWarehouseId();

            if (!destinationWarehouseId.equals(confirmWarehouseId)) {
                throw validationError("Bạn không thuộc kho nhận của phiếu này, không có quyền xác nhận");
            }
        }
        
        // Cập nhật phiếu
        transfer.setStatus(TransferStatus.COMPLETED);
        transferRepository.save(transfer);
        
        // Lấy danh sách Serial và chuyển kho
        List<String> serialIds = transfer.getDetails().stream()
                .map(TransferSerialDetail::getSerialId)
                .collect(Collectors.toList());
                
        List<InventorySerial> serials = inventorySerialRepository.findAllByIds(serialIds);
        Warehouse destinationWarehouse = new Warehouse();
        destinationWarehouse.setId(destinationWarehouseId);
        // Chuyển từng serial về kho đích và trạng thái sẵn sàng bán.
        for (InventorySerial serial : serials) {
            serial.setLifeCycleStatus(InventorySerialStatus.IN_STOCK);
            serial.setWarehouse(destinationWarehouse);
        }
        
        inventorySerialRepository.saveAll(serials);
    }


    @Transactional(readOnly = true)
    // Lấy phiếu luân chuyển liên quan đến một chi nhánh.
    public PageResult<TransferTicketResponse> getTransfers(String branchId, int page, int size) {
        String queryWarehouseId = null;
        if (branchId != null) {
            queryWarehouseId = branchRepository.findById(branchId)
                    .map(Branch::getWarehouseId)
                    .orElse(branchId);
        }
        
        PageResult<TransferTicketResponse> result = transferTicketMapper.listDomainToResponse(
                transferRepository.findAll(queryWarehouseId, page, size)
        );
        return result;
    }

    @Transactional(readOnly = true)
    // Tìm phiếu luân chuyển theo trạng thái và điều kiện sắp xếp.
    public PageResult<TransferTicketResponse> searchTransfers(String branchId, com.stu.edu.vn.Backend.interfaces.dto.transferticket.TransferTicketSearchRequest request, int page, int size) {
        String queryWarehouseId = null;
        if (branchId != null) {
            queryWarehouseId = branchRepository.findById(branchId)
                    .map(Branch::getWarehouseId)
                    .orElse(branchId);
        }
        
        PageResult<TransferTicketResponse> result = transferTicketMapper.listDomainToResponse(
                transferRepository.search(queryWarehouseId, request.getStatus(), request.getSortDirection(), page, size)
        );
        
        return result;
    }

    // Tạo lỗi validation thống nhất cho luồng luân chuyển.
    private BusinessException validationError(String message) {
        return new BusinessException(ErrorCode.VALIDATION_ERROR, message);
    }
}
