import { useCallback, useEffect, useRef, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { toast } from 'react-hot-toast';
import OrderService from '../../../../services/OrderService';
import { useAuth } from '../../../../contexts/AuthContext';
import useConfirmDialog from '../../../../hooks/useConfirmDialog';
import useReasonDialog from '../../../../hooks/useReasonDialog';

const DEFAULT_FILTERS = { keyword: '', status: '', sortDirection: 'desc' };

// Hook xử lý module Quản lý đơn hàng: tải dữ liệu, lọc, duyệt xuất kho và cập nhật trạng thái.
export default function useOrderManagement() {
  const { requestConfirm, confirmDialogProps } = useConfirmDialog();
  const { requestReason, reasonDialogProps } = useReasonDialog();
  const { user, isAdmin } = useAuth();

  // State lưu danh sách đơn hàng, trạng thái tải và phân trang.
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [submittingId, setSubmittingId] = useState(null);
  const [searchParams, setSearchParams] = useSearchParams();
  const page = parseInt(searchParams.get('page') || '0', 10);
  const limit = parseInt(searchParams.get('limit') || '10', 10);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);

  // State quản lý bộ lọc và các modal chi tiết/xuất kho.
  const [filters, setFilters] = useState(DEFAULT_FILTERS);
  const filtersRef = useRef(filters);
  const [isFilterOpen, setIsFilterOpen] = useState(false);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [selectedOrder, setSelectedOrder] = useState(null);
  const [isFulfillModalOpen, setIsFulfillModalOpen] = useState(false);
  const [orderToFulfill, setOrderToFulfill] = useState(null);
  const [isSubmitting, setIsSubmitting] = useState(false);

  const setPage = (newPage) => setSearchParams((current) => { current.set('page', newPage); return current; });
  const setLimit = (newLimit) => setSearchParams((current) => { current.set('limit', newLimit); current.set('page', 0); return current; });
  const handleFilterChange = (key, value) => { setFilters((current) => ({ ...current, [key]: value })); setPage(0); };
  const clearFilters = () => { setFilters(DEFAULT_FILTERS); setPage(0); };

  // Tải danh sách đơn theo chi nhánh, bộ lọc và trang hiện tại.
  const fetchOrders = useCallback(async () => {
    try {
      setLoading(true);
      const branchId = isAdmin ? '' : (user?.branch?.id || '');
      const activeFilters = filtersRef.current;
      const hasFilter = activeFilters.keyword || activeFilters.status || activeFilters.sortDirection !== 'desc';
      const response = hasFilter
        ? await OrderService.advancedSearch({ ...activeFilters, branchId, page, size: limit })
        : await OrderService.getAll(branchId, page, limit);
      const data = response?.data || [];
      setOrders(Array.isArray(data.data) ? data.data : []);
      setTotalPages(data.totalPages || 0);
      setTotalElements(data.totalElements || 0);
    } catch (error) {
      console.error(error);
      toast.error('Lỗi khi tải danh sách đơn hàng');
    } finally { setLoading(false); }
  }, [isAdmin, limit, page, user]);

  // Đồng bộ giá trị bộ lọc mới nhất cho request tìm kiếm thủ công.
  useEffect(() => {
    filtersRef.current = filters;
  }, [filters]);
  // Tải lại danh sách khi phân trang hoặc bộ lọc trạng thái/sắp xếp thay đổi.
  useEffect(() => {
    // eslint-disable-next-line react-hooks/set-state-in-effect
    fetchOrders();
  }, [fetchOrders, filters.status, filters.sortDirection]);

  const handleSearch = (event) => { event?.preventDefault(); setPage(0); fetchOrders(); };

  // Mở modal nhập lý do và từ chối đơn hàng.
  const handleCancelOrder = async (orderId) => {
    const reason = await requestReason({ title: 'Từ chối đơn hàng', label: 'Lý do từ chối', placeholder: 'Nhập lý do từ chối đơn hàng...', confirmText: 'Từ chối đơn' });
    if (reason === null) return;
    try {
      await OrderService.update(orderId, { status: 'CANCELLED', cancelReason: reason });
      toast.success('Đã từ chối đơn hàng thành công!');
      fetchOrders();
    } catch (error) { console.error(error); toast.error('Lỗi khi từ chối đơn hàng'); }
  };

  // Chuyển đơn chờ xử lý sang modal xuất kho hoặc đánh dấu đã giao vận.
  const handleUpdateStatus = async (orderId, currentStatus) => {
    if (currentStatus === "PENDING" || currentStatus === "PAID") {
      setOrderToFulfill(orders.find((order) => order.id === orderId));
      setIsFulfillModalOpen(true);
      return;
    }
    if (currentStatus !== "PROCESSING") return;
    setSubmittingId(orderId);
    try {
      await OrderService.update(orderId, { status: "SHIPPED" });
      toast.success("Cập nhật trạng thái thành công!");
      fetchOrders();
    } catch (error) {
      console.error(error);
      toast.error("Lỗi cập nhật trạng thái");
    } finally {
      setSubmittingId(null);
    }
  };

  // Gửi danh sách serial để duyệt đơn và xuất kho.
  const handleFulfillSubmit = async (serialCodes) => {
    try {
      setIsSubmitting(true);
      await OrderService.fulfill({
        orderId: orderToFulfill.id,
        adminId: user?.id || "admin",
        branchId: user?.branch?.id || "",
        serialCodes,
      });
      toast.success("Duyệt đơn và xuất kho thành công!");
      setIsFulfillModalOpen(false);
      fetchOrders();
    } catch (error) {
      console.error(error);
      toast.error(error.response?.data?.message || "Lỗi khi xác nhận đơn");
    } finally {
      setIsSubmitting(false);
    }
  };

  // Xác nhận giao thất bại và chuyển đơn sang quy trình hàng hoàn.
  const handleMarkReturned = async (orderId) => {
    const confirmed = await requestConfirm({
      title: "Xác nhận giao thất bại",
      message:
        "Xác nhận đơn giao thất bại và chuyển sang quy trình kiểm tra hàng hoàn?",
      confirmText: "Chuyển hàng hoàn",
      variant: "danger",
    });
    if (!confirmed) return;
    try {
      setSubmittingId(orderId);
      await OrderService.update(orderId, { status: "RETURNED" });
      toast.success("Đã chuyển đơn sang danh sách hàng hoàn cần kiểm tra.");
      fetchOrders();
    } catch (error) {
      console.error(error);
      toast.error(
        error.response?.data?.message || "Không thể đánh dấu đơn hoàn hàng.",
      );
    } finally {
      setSubmittingId(null);
    }
  };

  const openDetailModal = (order) => { setSelectedOrder(order); setIsModalOpen(true); };

  return {
    // Dữ liệu và phân trang
    user, orders, loading, submittingId, page, setPage, limit, setLimit, totalPages, totalElements,
    // Bộ lọc và modal
    filters, isFilterOpen, setIsFilterOpen, isModalOpen, setIsModalOpen, selectedOrder,
    isFulfillModalOpen, setIsFulfillModalOpen, orderToFulfill, isSubmitting,
    // Các hàm xử lý
    handleFilterChange, clearFilters, handleSearch, handleCancelOrder, handleUpdateStatus,
    handleFulfillSubmit, handleMarkReturned, openDetailModal, confirmDialogProps, reasonDialogProps,
  };
}
