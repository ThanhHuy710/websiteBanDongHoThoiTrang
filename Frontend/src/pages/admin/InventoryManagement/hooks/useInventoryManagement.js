import { useCallback, useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import toast from 'react-hot-toast';
import BranchService from '../../../../services/BranchService';
import InventorySerialService from '../../../../services/InventorySerialService';

// Hook xử lý module Danh sách kho hàng: tải serial, lọc chi nhánh/trạng thái và phân trang.
export default function useInventoryManagement() {
  // State quản lý bộ lọc, danh sách chi nhánh và serial vật lý.
  const [filters, setFilters] = useState({ branchId: '', status: '', sortDir: 'DESC' });
  const [branches, setBranches] = useState([]);
  const [serials, setSerials] = useState([]);
  const [loading, setLoading] = useState(true);
  const [searchParams, setSearchParams] = useSearchParams();
  const page = Number.parseInt(searchParams.get('page') || '0', 10);
  const limit = Number.parseInt(searchParams.get('limit') || '10', 10);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);

  const setPage = (value) => setSearchParams((current) => { const next = new URLSearchParams(current); next.set('page', value); return next; });
  const setLimit = (value) => setSearchParams((current) => { const next = new URLSearchParams(current); next.set('limit', value); next.set('page', 0); return next; });

  // Tải danh sách chi nhánh cho bộ lọc khi mở module.
  useEffect(() => {
    const loadBranches = async () => {
      try {
        const response = await BranchService.getAll(0, 100);
        setBranches(response?.data?.data || []);
      } catch (error) { console.error(error); toast.error('Không thể tải danh sách chi nhánh.'); }
    };
    loadBranches();
  }, []);

  // Tải danh sách serial theo bộ lọc và trang hiện tại.
  const loadSerials = useCallback(async () => {
    try {
      setLoading(true);
      const response = await InventorySerialService.getAll({ ...filters, page, size: limit });
      const pageResult = response?.data || {};
      setSerials(pageResult.data || []);
      setTotalPages(pageResult.totalPages || 0);
      setTotalElements(pageResult.totalElements || 0);
    } catch (error) {
      console.error(error);
      toast.error(error.response?.data?.message || 'Không thể tải danh sách kho hàng.');
    } finally { setLoading(false); }
  }, [filters, limit, page]);

  // Tải lại serial khi bộ lọc hoặc phân trang thay đổi.
  useEffect(() => {
    // eslint-disable-next-line react-hooks/set-state-in-effect
    loadSerials();
  }, [loadSerials]);

  // Cập nhật một điều kiện lọc và quay về trang đầu.
  const updateFilter = (field, value) => { setFilters((current) => ({ ...current, [field]: value })); setPage(0); };

  return {
    // Dữ liệu hiển thị
    branches, serials, loading, totalPages, totalElements,
    // Bộ lọc và phân trang
    filters, updateFilter, page, setPage, limit, setLimit,
  };
}
