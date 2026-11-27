import { useCallback, useEffect, useMemo, useState } from 'react';
import toast from 'react-hot-toast';
import OrderService from '../../../../services/OrderService';

// Hook xử lý module Hàng hoàn: tải danh sách, tìm kiếm, phân trang và chọn đơn kiểm kho.
export default function useOrderReturnManagement() {
  // State lưu danh sách đơn hoàn, trạng thái tải và phân trang.
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [page, setPage] = useState(0);
  const [limit, setLimit] = useState(10);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [search, setSearch] = useState('');
  const [selectedOrderId, setSelectedOrderId] = useState(null);

  // Tải danh sách đơn hoàn đang chờ kiểm kho.
  const loadOrders = useCallback(async () => {
    try {
      setLoading(true);
      const response = await OrderService.getReturnedOrders(page, limit);
      const pageResult = response?.data || {};
      setOrders(pageResult.data || []);
      setTotalPages(pageResult.totalPages || 0);
      setTotalElements(pageResult.totalElements || 0);
    } catch (error) {
      console.error(error);
      toast.error(error.response?.data?.message || 'Không thể tải danh sách hàng hoàn.');
    } finally { setLoading(false); }
  }, [limit, page]);

  // Tải lại danh sách khi phân trang thay đổi.
  useEffect(() => {
    // eslint-disable-next-line react-hooks/set-state-in-effect
    loadOrders();
  }, [loadOrders]);

  // Lọc nhanh danh sách hiện tại theo mã đơn hoặc tên khách hàng.
  const visibleOrders = useMemo(() => {
    const keyword = search.trim().toLowerCase();
    if (!keyword) return orders;
    return orders.filter((order) => order.id?.toLowerCase().includes(keyword)
      || order.user?.fullName?.toLowerCase().includes(keyword)
      || order.userName?.toLowerCase().includes(keyword));
  }, [orders, search]);

  return {
    // Dữ liệu và phân trang
    visibleOrders, loading, page, setPage, limit, setLimit, totalPages, totalElements,
    // Tìm kiếm và modal xử lý
    search, setSearch, selectedOrderId, setSelectedOrderId, loadOrders,
  };
}
