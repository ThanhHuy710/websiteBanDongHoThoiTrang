package com.stu.edu.vn.Backend.application.services.warranty;

import com.stu.edu.vn.Backend.domain.common.PageResult;
import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;
import com.stu.edu.vn.Backend.domain.model.ElectronicWarranty;
import com.stu.edu.vn.Backend.domain.model.InventorySerial;
import com.stu.edu.vn.Backend.domain.model.InventorySerialStatus;
import com.stu.edu.vn.Backend.domain.model.User;
import com.stu.edu.vn.Backend.domain.model.WarrantyProcessingStatus;
import com.stu.edu.vn.Backend.domain.model.WarrantyReceipt;
import com.stu.edu.vn.Backend.domain.model.WarrantyClaimType;
import com.stu.edu.vn.Backend.domain.repository.ElectronicWarrantyRepository;
import com.stu.edu.vn.Backend.domain.repository.InventorySerialRepository;
import com.stu.edu.vn.Backend.domain.repository.BranchRepository;
import com.stu.edu.vn.Backend.domain.repository.UserRepository;
import com.stu.edu.vn.Backend.domain.repository.WarrantyReceiptRepository;
import com.stu.edu.vn.Backend.interfaces.dto.warranty.CreateWarrantyClaimRequest;
import com.stu.edu.vn.Backend.interfaces.dto.warranty.UpdateWarrantyClaimStatusRequest;
import com.stu.edu.vn.Backend.interfaces.dto.warranty.WarrantyClaimResponse;
import com.stu.edu.vn.Backend.interfaces.mapper.WarrantyReceiptMapper;
import com.stu.edu.vn.Backend.interfaces.mapper.BranchMapper;
import com.stu.edu.vn.Backend.domain.service.WarrantyClaimPolicy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.math.BigDecimal;

// Điều phối yêu cầu bảo hành online, trạng thái, chi phí và email thông báo.
@Service("warrantyReceiptService")
@RequiredArgsConstructor
public class WarrantyReceiptService {

    private static final Set<WarrantyProcessingStatus> OPEN_STATUSES = EnumSet.of(
            WarrantyProcessingStatus.PENDING,
            WarrantyProcessingStatus.APPROVED_WAITING_SEND,
            WarrantyProcessingStatus.RECEIVING,
            WarrantyProcessingStatus.FIXING
    );

    private final WarrantyReceiptRepository receiptRepository;
    private final ElectronicWarrantyRepository warrantyRepository;
    private final InventorySerialRepository inventorySerialRepository;
    private final UserRepository userRepository;
    private final WarrantyReceiptMapper receiptMapper;
    private final WarrantyEmailService warrantyEmailService;
    private final BranchRepository branchRepository;
    private final BranchMapper branchMapper;
    private final WarrantyClaimPolicy warrantyClaimPolicy;
    private final WarrantyTrackingCodeGenerator trackingCodeGenerator;

    @Transactional(readOnly = true)
    // Lấy danh sách yêu cầu bảo hành theo trạng thái và phân trang.
    public PageResult<WarrantyClaimResponse> getAll(
            String actor,
            int page,
            int size) {
        validatePagination(page, size);
        User employee = resolveEmployeeWithBranch(actor);
        return mapPage(receiptRepository.findAll(
                null,
                null,
                "DESC",
                employee.getBranch().getId(),
                page,
                size
        ));
    }

    @Transactional(readOnly = true)
    // Tìm yêu cầu bảo hành theo chi nhánh, từ khóa và sắp xếp.
    public PageResult<WarrantyClaimResponse> advancedSearch(
            String actor,
            String search,
            WarrantyProcessingStatus status,
            String sortDir,
            int page,
            int size) {
        validatePagination(page, size);
        User employee = resolveEmployeeWithBranch(actor);
        return mapPage(receiptRepository.findAll(
                search,
                status,
                sortDir,
                employee.getBranch().getId(),
                page,
                size
        ));
    }

    @Transactional(readOnly = true)
    // Lấy lịch sử yêu cầu bảo hành của người dùng đăng nhập.
    public PageResult<WarrantyClaimResponse> getMyClaims(String actor, int page, int size) {
        validatePagination(page, size);
        User user = resolveUser(actor);
        return mapPage(receiptRepository.findByBuyerUserId(user.getId(), page, size));
    }

    @Transactional(readOnly = true)
    // Lấy chi tiết yêu cầu bảo hành theo mã.
    public WarrantyClaimResponse getById(String id) {
        return toResponse(findOrThrow(id));
    }

    @Transactional
    // Tạo yêu cầu online sau khi kiểm tra quyền sở hữu và chính sách dịch vụ.
    public WarrantyClaimResponse createOnlineClaim(
            String actor,
            CreateWarrantyClaimRequest request) {
        User customer = resolveUser(actor);
        ElectronicWarranty warranty = warrantyRepository.findById(request.getWarrantyId())
                .orElseThrow(() -> new BusinessException(ErrorCode.ELECTRONIC_WARRANTY_NOT_FOUND));

        // Chỉ chủ sở hữu thẻ bảo hành mới được tạo yêu cầu online.
        if (warranty.getBuyerUserId() == null
                || !warranty.getBuyerUserId().equals(customer.getId())) {
            throw new BusinessException(
                    ErrorCode.UNAUTHORIZED,
                    "Bạn không có quyền tạo yêu cầu cho bảo hành điện tử này."
            );
        }
        LocalDate requestedDate = LocalDate.now();
        warrantyClaimPolicy.validateAvailable(warranty, request.getClaimType(), requestedDate);
        // Mỗi thẻ chỉ được có một yêu cầu đang mở tại cùng thời điểm.
        if (receiptRepository.existsByWarrantyIdAndStatusIn(warranty.getId(), OPEN_STATUSES)) {
            throw new BusinessException(ErrorCode.WARRANTY_CLAIM_ALREADY_OPEN);
        }
        receiptRepository.findSaleBranchIdByWarrantyId(warranty.getId())
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.VALIDATION_ERROR,
                        "Không xác định được chi nhánh đã bán sản phẩm bảo hành này."
                ));

        WarrantyReceipt receipt = receiptMapper.requestToDomain(request);
        receipt.setWarranty(warranty);
        receipt.setClaimType(request.getClaimType());
        receipt.setReceiverStaff(null);
        receipt.setDefectDescription(request.getDefectDescription().trim());
        receipt.setAttachedImages(normalizeText(request.getAttachedImages()));
        receipt.setProcessingStatus(WarrantyProcessingStatus.PENDING);
        receipt.setReceiptDate(LocalDateTime.now());
        receipt.setRepairLocation("ONLINE");
        receipt.setEstimatedCost(warrantyClaimPolicy.getFixedServiceCost(
                warranty,
                request.getClaimType(),
                requestedDate
        ));
        receipt.validate();

        return toResponse(receiptRepository.save(receipt));
    }

    @Transactional
    // Cập nhật trạng thái, phản hồi kỹ thuật và chi phí của yêu cầu.
    public WarrantyClaimResponse updateStatus(
            String id,
            String actor,
            UpdateWarrantyClaimStatusRequest request) {
        User staff = resolveEmployeeWithBranch(actor);
        WarrantyReceipt receipt = findForEmployeeOrThrow(id, staff.getBranchId());
        WarrantyProcessingStatus currentStatus = receipt.getProcessingStatus();
        WarrantyProcessingStatus nextStatus = request.getStatus();

        validateTransition(currentStatus, nextStatus);

        // Sinh mã một lần khi duyệt để email và API cùng dùng dữ liệu đã lưu.
        if (nextStatus == WarrantyProcessingStatus.APPROVED_WAITING_SEND
                && (receipt.getOutboundTrackingCode() == null
                || receipt.getOutboundTrackingCode().isBlank())) {
            receipt.setOutboundTrackingCode(trackingCodeGenerator.generateUniqueCode());
        }

        // Đồng bộ vòng đời serial khi chi nhánh nhận máy hoặc hoàn tất sửa chữa.
        synchronizeSerialLifecycle(receipt.getWarrantyId(), currentStatus, nextStatus);

        // Ghi nhận nhân viên đầu tiên tiếp nhận xử lý yêu cầu.
        if (receipt.getReceiverStaffId() == null) {
            receipt.setReceiverStaff(staff);
        }
        receipt.setProcessingStatus(nextStatus);
        if (request.getRepairSolution() != null) {
            receipt.setRepairSolution(normalizeText(request.getRepairSolution()));
        }
        if (request.getShippingNote() != null) {
            receipt.setShippingNote(normalizeText(request.getShippingNote()));
        }
        if (request.getEstimatedCost() != null) {
            receipt.setEstimatedCost(request.getEstimatedCost());
        }
        applyCostPolicy(receipt, request);
        receipt.validate();

        WarrantyReceipt savedReceipt = receiptRepository.save(receipt);
        WarrantyClaimResponse response = toResponse(savedReceipt);

        // Chỉ gửi hướng dẫn một lần khi vừa chuyển sang trạng thái đã duyệt.
        if (currentStatus != WarrantyProcessingStatus.APPROVED_WAITING_SEND
                && nextStatus == WarrantyProcessingStatus.APPROVED_WAITING_SEND) {
            ElectronicWarranty warranty = warrantyRepository.findById(savedReceipt.getWarrantyId())
                    .orElseThrow(() -> new BusinessException(ErrorCode.ELECTRONIC_WARRANTY_NOT_FOUND));
            User customer = userRepository.findById(warranty.getBuyerUserId())
                    .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_EXISTED));
            sendApprovalEmailAfterCommit(
                    customer,
                    savedReceipt.getId(),
                    savedReceipt.getOutboundTrackingCode(),
                    staff
            );
        }

        return response;
    }

    @Transactional
    // Xóa mềm yêu cầu bảo hành khi người thao tác có quyền.
    public void delete(String id, String actor) {
        User employee = resolveEmployeeWithBranch(actor);
        findForEmployeeOrThrow(id, employee.getBranchId());
        receiptRepository.softDeleteById(id);
    }

    @Transactional(readOnly = true)
    // Kiểm tra khách sở hữu hoặc nhân viên cùng chi nhánh có thể truy cập phiếu.
    public boolean canAccessClaim(String claimId, String actor) {
        User user;
        try {
            user = resolveUser(actor);
        } catch (BusinessException exception) {
            return false;
        }

        boolean owner = receiptRepository.findById(claimId)
                .flatMap(receipt -> warrantyRepository.findById(receipt.getWarrantyId()))
                .map(ElectronicWarranty::getBuyerUserId)
                .filter(user.getId()::equals)
                .isPresent();
        if (owner) {
            return true;
        }

        return user.getBranchId() != null
                && ("ADMIN".equals(user.getRole()) || "STAFF".equals(user.getRole()))
                && receiptRepository.findByIdAndBranchId(claimId, user.getBranchId()).isPresent();
    }

    @Transactional(readOnly = true)
    // Kiểm tra yêu cầu có thuộc người dùng đăng nhập hay không.
    public boolean isClaimOwner(String claimId, String actor) {
        return receiptRepository.findById(claimId)
                .flatMap(receipt -> warrantyRepository.findById(receipt.getWarrantyId()))
                .map(ElectronicWarranty::getBuyerUserId)
                .map(ownerId -> {
                    if (ownerId.equals(actor)) {
                        return true;
                    }
                    return userRepository.findByUsername(actor)
                            .map(User::getId)
                            .filter(ownerId::equals)
                            .isPresent();
                })
                .orElse(false);
    }

    // Kiểm tra chuyển trạng thái bảo hành theo luồng cho phép.
    private void validateTransition(
            WarrantyProcessingStatus current,
            WarrantyProcessingStatus next) {
        boolean valid = switch (current) {
            case PENDING -> next == WarrantyProcessingStatus.APPROVED_WAITING_SEND
                    || next == WarrantyProcessingStatus.REJECTED;
            case APPROVED_WAITING_SEND -> next == WarrantyProcessingStatus.RECEIVING
                    || next == WarrantyProcessingStatus.REJECTED;
            case RECEIVING -> next == WarrantyProcessingStatus.FIXING;
            case FIXING -> next == WarrantyProcessingStatus.COMPLETED;
            case REJECTED, COMPLETED -> false;
        };
        // Từ chối mọi chuyển trạng thái ngoài sơ đồ nghiệp vụ cho phép.
        if (!valid) {
            throw new BusinessException(
                    ErrorCode.INVALID_WARRANTY_STATUS_TRANSITION,
                    "Không thể chuyển trạng thái bảo hành từ " + current + " sang " + next + "."
            );
        }
    }

    // Chuyển serial sang trạng thái bảo hành khi nhận máy và trả về trạng thái đã bán khi hoàn tất.
    private void synchronizeSerialLifecycle(
            String warrantyId,
            WarrantyProcessingStatus currentStatus,
            WarrantyProcessingStatus nextStatus) {
        boolean receivingDevice = currentStatus == WarrantyProcessingStatus.APPROVED_WAITING_SEND
                && nextStatus == WarrantyProcessingStatus.RECEIVING;
        boolean completingRepair = currentStatus == WarrantyProcessingStatus.FIXING
                && nextStatus == WarrantyProcessingStatus.COMPLETED;
        if (!receivingDevice && !completingRepair) {
            return;
        }

        ElectronicWarranty warranty = warrantyRepository.findById(warrantyId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ELECTRONIC_WARRANTY_NOT_FOUND));
        if (warranty.getSerialId() == null) {
            throw new BusinessException(ErrorCode.INVENTORY_SERIAL_NOT_FOUND);
        }
        List<InventorySerial> serials = inventorySerialRepository.findAllByIdsWithLock(
                List.of(warranty.getSerialId())
        );
        if (serials.size() != 1) {
            throw new BusinessException(ErrorCode.INVENTORY_SERIAL_NOT_FOUND);
        }

        InventorySerial serial = serials.getFirst();
        InventorySerialStatus expectedStatus = receivingDevice
                ? InventorySerialStatus.SOLD
                : InventorySerialStatus.IN_WARRANTY;
        InventorySerialStatus targetStatus = receivingDevice
                ? InventorySerialStatus.IN_WARRANTY
                : InventorySerialStatus.SOLD;

        // Không ghi đè trạng thái nếu serial đang tham gia một nghiệp vụ khác.
        if (serial.getLifeCycleStatus() != expectedStatus) {
            throw new BusinessException(
                    ErrorCode.VALIDATION_ERROR,
                    "Serial " + serial.getSerialNumber() + " phải ở trạng thái "
                            + expectedStatus + " trước khi chuyển phiếu sang " + nextStatus + "."
            );
        }

        serial.setLifeCycleStatus(targetStatus);
        inventorySerialRepository.save(serial);
    }

    // Đăng ký gửi email duyệt chỉ sau khi transaction commit thành công.
    private void sendApprovalEmailAfterCommit(
            User customer,
            String receiptId,
            String outboundTrackingCode,
            User staff) {
        Runnable sendEmail = () -> warrantyEmailService.sendWarrantyApprovalEmail(
                customer.getFullName(),
                customer.getEmail(),
                receiptId,
                outboundTrackingCode,
                staff.getBranch()
        );

        // Gửi ngay khi không có transaction synchronization đang hoạt động.
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            sendEmail.run();
            return;
        }

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            // Gửi email sau khi dữ liệu duyệt đã được lưu chắc chắn.
            public void afterCommit() {
                sendEmail.run();
            }
        });
    }

    // Map phiếu bảo hành và bổ sung dữ liệu hiển thị liên quan.
    private WarrantyClaimResponse toResponse(WarrantyReceipt receipt) {
        ElectronicWarranty warranty = warrantyRepository.findById(receipt.getWarrantyId())
                .orElseThrow(() -> new BusinessException(ErrorCode.ELECTRONIC_WARRANTY_NOT_FOUND));
        receipt.setWarranty(warranty);
        if (receipt.getReceiverStaffId() != null) {
            receipt.setReceiverStaff(userRepository.findById(receipt.getReceiverStaffId())
                    .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_EXISTED)));
        }
        WarrantyClaimResponse response = receiptMapper.domainToResponse(receipt);
        LocalDate requestedDate = receipt.getReceiptDate() == null
                ? LocalDate.now()
                : receipt.getReceiptDate().toLocalDate();
        var eligibility = warrantyClaimPolicy.evaluate(
                warranty,
                receipt.getClaimType(),
                requestedDate
        );
        response.setComplimentary(eligibility.complimentary());
        response.setPolicyMessage(eligibility.message());
        receiptRepository.findSaleBranchIdByWarrantyId(warranty.getId())
                .flatMap(branchRepository::findById)
                .map(branchMapper::domainToResponse)
                .ifPresent(response::setBranch);
        return response;
    }

    // Áp dụng mức phí cố định hoặc miễn phí theo loại dịch vụ và thời hạn.
    private void applyCostPolicy(
            WarrantyReceipt receipt,
            UpdateWarrantyClaimStatusRequest request) {
        ElectronicWarranty warranty = warrantyRepository.findById(receipt.getWarrantyId())
                .orElseThrow(() -> new BusinessException(ErrorCode.ELECTRONIC_WARRANTY_NOT_FOUND));
        LocalDate requestedDate = receipt.getReceiptDate() == null
                ? LocalDate.now()
                : receipt.getReceiptDate().toLocalDate();
        // Dịch vụ đặc quyền dùng phí cố định theo chính sách hệ thống.
        if (receipt.getClaimType() != WarrantyClaimType.NORMAL_REPAIR) {
            BigDecimal fixedCost = warrantyClaimPolicy.getFixedServiceCost(
                    warranty,
                    receipt.getClaimType(),
                    requestedDate
            );
            if (request.getEstimatedCost() != null
                    && request.getEstimatedCost().compareTo(fixedCost) != 0) {
                throw new BusinessException(
                        ErrorCode.VALIDATION_ERROR,
                        "Chi phí dịch vụ được hệ thống quy định cố định và không thể chỉnh sửa."
                );
            }
            receipt.setEstimatedCost(fixedCost);
        }
    }

    // Map trang domain phiếu bảo hành sang trang response.
    private PageResult<WarrantyClaimResponse> mapPage(PageResult<WarrantyReceipt> result) {
        return new PageResult<>(
                result.getData().stream().map(this::toResponse).toList(),
                result.getCurrentPage(),
                result.getTotalPages(),
                result.getTotalElements()
        );
    }

    // Tìm yêu cầu bảo hành hoặc báo lỗi không tồn tại.
    private WarrantyReceipt findOrThrow(String id) {
        return receiptRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.WARRANTY_RECEIPT_NOT_FOUND));
    }

    // Tìm yêu cầu thuộc phạm vi chi nhánh của nhân viên.
    private WarrantyReceipt findForEmployeeOrThrow(String id, String branchId) {
        return receiptRepository.findByIdAndBranchId(id, branchId)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.UNAUTHORIZED,
                        "Yêu cầu bảo hành không thuộc chi nhánh của bạn."
                ));
    }

    // Xác định nhân viên và bắt buộc có chi nhánh tiếp nhận.
    private User resolveEmployeeWithBranch(String actor) {
        User employee = resolveUser(actor);
        if (!("ADMIN".equals(employee.getRole()) || "STAFF".equals(employee.getRole()))
                || employee.getBranchId() == null) {
            throw new BusinessException(
                    ErrorCode.UNAUTHORIZED,
                    "Tài khoản nhân viên chưa được gán chi nhánh."
            );
        }
        return employee;
    }

    // Xác định người dùng theo định danh đăng nhập.
    private User resolveUser(String actor) {
        return userRepository.findById(actor)
                .or(() -> userRepository.findByUsername(actor))
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_EXISTED));
    }

    // Chuẩn hóa từ khóa tìm kiếm rỗng thành null.
    private String normalizeSearch(String search) {
        return search == null || search.isBlank() ? null : search.trim();
    }

    // Chuẩn hóa nội dung tùy chọn trước khi lưu.
    private String normalizeText(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    // Giới hạn tham số phân trang trong phạm vi API cho phép.
    private void validatePagination(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Phân trang không hợp lệ.");
        }
    }
}
