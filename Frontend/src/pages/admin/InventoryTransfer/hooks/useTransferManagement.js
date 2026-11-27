import { useCallback, useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { toast } from 'react-hot-toast';
import { useAuth } from '../../../../contexts/AuthContext';
import InventoryTransferService from '../../../../services/InventoryTransferService';
import useConfirmDialog from '../../../../hooks/useConfirmDialog';

const DEFAULT_FILTERS = { status: "", sortDirection: "DESC" };

// Hook xử lý module Luân chuyển kho: tải phiếu, lọc, phân trang và cập nhật trạng thái.
export default function useTransferManagement() {
  const { requestConfirm, confirmDialogProps } = useConfirmDialog();
  const { user, isAdmin } = useAuth();
  // State lưu danh sách phiếu, trạng thái tải và phân trang.
  const [transfers, setTransfers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [searchParams, setSearchParams] = useSearchParams();
  const page = parseInt(searchParams.get('page') || '0', 10);
  const limit = parseInt(searchParams.get('limit') || '10', 10);
  const [totalPages, setTotalPages] = useState(1);
  const [totalElements, setTotalElements] = useState(0);
  const [submittingId, setSubmittingId] = useState(null);

  // State quản lý bộ lọc và modal chi tiết phiếu.
  const [showFilter, setShowFilter] = useState(false);
  const [filters, setFilters] = useState(DEFAULT_FILTERS);
  const [isDetailModalOpen, setIsDetailModalOpen] = useState(false);
  const [selectedTransfer, setSelectedTransfer] = useState(null);

  const setPage = (newPage) =>
    setSearchParams((current) => {
      current.set("page", newPage);
      return current;
    });
  const setLimit = (newLimit) =>
    setSearchParams((current) => {
      current.set("limit", newLimit);
      current.set("page", 0);
      return current;
    });
  const clearFilters = () => {
    setFilters(DEFAULT_FILTERS);
    setPage(0);
  };

  // Tải danh sách phiếu luân chuyển theo bộ lọc và trang hiện tại.
  const fetchTransfers = useCallback(async () => {
    setLoading(true);
    try {
      const activeFilters = Object.fromEntries(
        Object.entries(filters).filter(([, value]) => value !== ""),
      );
      const response = await InventoryTransferService.searchTransfers(activeFilters, page, limit);
      const pageResult = response?.data;
      if (pageResult?.data) {
        setTransfers(pageResult.data);
        setTotalPages(pageResult.totalPages || 1);
        setTotalElements(pageResult.totalElements || 0);
      }
    } catch (error) { console.error('Lỗi tải phiếu luân chuyển:', error); toast.error('Lỗi khi tải danh sách phiếu'); }
    finally { setLoading(false); }
  }, [filters, limit, page]);

  // Tải lại danh sách khi bộ lọc hoặc phân trang thay đổi.
  useEffect(() => {
    // eslint-disable-next-line react-hooks/set-state-in-effect
    fetchTransfers();
  }, [fetchTransfers]);

  // Xác nhận đã nhận đủ hàng vật lý của phiếu.
  const handleConfirm = async (transferId) => {
    const confirmed = await requestConfirm({ 
      title: 'Xác nhận nhận hàng', 
      message: 'Bạn xác nhận đã nhận đủ hàng vật lý của phiếu này?', 
      confirmText: 'Đã nhận đủ' });
    if (!confirmed) return;
    setSubmittingId(transferId);
    try {
      await InventoryTransferService.confirmTransfer(transferId);
      toast.success("Xác nhận nhận hàng thành công!");
      fetchTransfers();
    } catch (error) {
      console.error("Lỗi xác nhận phiếu:", error);
      toast.error(
        error?.response?.data?.message || "Lỗi khi xác nhận nhận hàng",
      );
    } finally {
      setSubmittingId(null);
    }
  };

  // Xác nhận duyệt phiếu xin hàng.
  const handleApprove = async (transferId) => {
    const confirmed = await requestConfirm({
      title: "Duyệt phiếu xin hàng",
      message: "Bạn xác nhận duyệt phiếu xin hàng này?",
      confirmText: "Duyệt phiếu",
    });
    if (!confirmed) return;
    setSubmittingId(transferId);
    try {
      await InventoryTransferService.approveTransfer(transferId);
      toast.success("Duyệt phiếu xin hàng thành công!");
      fetchTransfers();
    } catch (error) {
      console.error("Lỗi duyệt phiếu:", error);
      toast.error(error?.response?.data?.message || "Lỗi khi duyệt phiếu");
    } finally {
      setSubmittingId(null);
    }
  };

  // Xác nhận bắt đầu vận chuyển phiếu đã duyệt.
  const handleShip = async (transferId) => {
    const confirmed = await requestConfirm({
      title: "Bắt đầu vận chuyển",
      message: "Bạn xác nhận bắt đầu chuyển hàng đi?",
      confirmText: "Bắt đầu chuyển",
    });
    if (!confirmed) return;
    setSubmittingId(transferId);
    try {
      await InventoryTransferService.shipTransfer(transferId);
      toast.success("Bắt đầu vận chuyển hàng!");
      fetchTransfers();
    } catch (error) {
      console.error("Lỗi chuyển trạng thái:", error);
      toast.error(
        error?.response?.data?.message || "Lỗi khi chuyển trạng thái",
      );
    } finally {
      setSubmittingId(null);
    }
  };

  // Hủy phiếu chưa xuất hàng và giải phóng các serial đang được giữ.
  const handleCancel = async (transferId) => {
    const confirmed = await requestConfirm({
      title: "Hủy phiếu luân chuyển",
      message: "Các serial trong phiếu sẽ được trả lại trạng thái sẵn sàng bán. Bạn có chắc muốn hủy?",
      confirmText: "Hủy phiếu",
      variant: "danger",
    });
    if (!confirmed) return;
    setSubmittingId(transferId);
    try {
      await InventoryTransferService.cancelTransfer(transferId);
      toast.success("Đã hủy phiếu và hoàn serial về kho.");
      fetchTransfers();
    } catch (error) {
      console.error("Lỗi hủy phiếu luân chuyển:", error);
      toast.error(error?.response?.data?.message || "Không thể hủy phiếu luân chuyển");
    } finally {
      setSubmittingId(null);
    }
  };

  const openDetail = (transfer) => {
    setSelectedTransfer(transfer);
    setIsDetailModalOpen(true);
  };

  return {
    // Dữ liệu và phân trang
    user, isAdmin, transfers, loading, page, setPage, limit, setLimit, totalPages, totalElements, submittingId,
    // Bộ lọc và modal
    showFilter, setShowFilter, filters, setFilters, clearFilters,
    isDetailModalOpen, setIsDetailModalOpen, selectedTransfer, openDetail,
    // Các hàm xử lý
    handleConfirm, handleApprove, handleShip, handleCancel, confirmDialogProps,
  };
}
