import { useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import toast from 'react-hot-toast';
import DiscountService from '../../../../services/DiscountService';

const DEFAULT_FILTERS = { keyword: '', typeId: '', status: '', sortBy: 'startDate', sortDirection: 'desc' };

// Hook xử lý module Quản lý mã giảm giá: tải dữ liệu, lọc, phân trang, CRUD và modal.
export default function useDiscountManagement() {
  // State lưu danh sách mã giảm giá, loại giảm giá và trạng thái tải.
  const [discounts, setDiscounts] = useState([]);
  const [discountTypes, setDiscountTypes] = useState([]);
  const [loading, setLoading] = useState(true);
  const [searchParams, setSearchParams] = useSearchParams(); //Đường dẫn url
  const page = parseInt(searchParams.get('page') || '0', 10);
  const limit = parseInt(searchParams.get('limit') || '10', 10);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);

  // State quản lý bộ lọc và các modal thao tác.
  const [filters, setFilters] = useState({
    ...DEFAULT_FILTERS,
    keyword: searchParams.get('keyword') || '',
    typeId: searchParams.get('typeId') || '',
    status: searchParams.get('status') || '',
    sortBy: searchParams.get('sortBy') || 'startDate',
    sortDirection: searchParams.get('sortDirection') || 'desc',
  });
  const [isFilterOpen, setIsFilterOpen] = useState(false);
  const [isFormModalOpen, setIsFormModalOpen] = useState(false);
  const [isDeleteModalOpen, setIsDeleteModalOpen] = useState(false);
  const [selectedDiscount, setSelectedDiscount] = useState(null);
  const [isSubmitting, setIsSubmitting] = useState(false);

  // Tải danh sách mã giảm giá theo bộ lọc và trang hiện tại.
  const fetchDiscounts = async () => {
    try {
      setLoading(true);
      const hasAdvancedFilter = filters.keyword || filters.typeId || filters.status
        || filters.sortBy !== 'startDate' || filters.sortDirection !== 'desc';
      const response = hasAdvancedFilter
        ? await DiscountService.advancedSearch({ ...filters, page, size: limit })
        : await DiscountService.getDiscounts(page, limit);
      const json = response.data?.success !== undefined ? response.data : response;
      if (json?.success) {
        const pageResult = json.data;
        setDiscounts(Array.isArray(pageResult) ? pageResult : (pageResult?.data || []));
        setTotalPages(pageResult?.totalPages || 0);
        setTotalElements(pageResult?.totalElements || 0);
      }
    } catch {
      toast.error('Lỗi khi tải danh sách mã giảm giá');
    } finally {
      setLoading(false);
    }
  };

  // Tải danh sách loại giảm giá cho bộ lọc và form.
  const fetchDiscountTypes = async () => {
    try {
      const response = await DiscountService.getDiscountTypes();
      const json = response.data?.success !== undefined ? response.data : response;
      if (json?.success) setDiscountTypes(json.data);
    } catch (error) {
      console.error(error);
    }
  };

  // Tải lại danh sách khi phân trang hoặc bộ lọc lựa chọn thay đổi.
  useEffect(() => {
    // eslint-disable-next-line react-hooks/set-state-in-effect
    fetchDiscounts();
    // Search text is applied only after submit; other filters reload immediately.
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [page, limit, filters.typeId, filters.status, filters.sortBy, filters.sortDirection]);

  // Tải dữ liệu loại giảm giá khi mở module.
  useEffect(() => {
    // eslint-disable-next-line react-hooks/set-state-in-effect
    fetchDiscountTypes();
  }, []);

  // Áp dụng từ khóa tìm kiếm và đưa phân trang về trang đầu.
  const handleSearch = (event) => {
    event.preventDefault();
    setSearchParams({ page: '0', limit: limit.toString(), keyword: filters.keyword });
    fetchDiscounts();
  };

  const setPage = (newPage) => setSearchParams({ page: newPage.toString(), limit: limit.toString(), keyword: filters.keyword });
  const setLimit = (newLimit) => setSearchParams({ page: '0', limit: newLimit.toString(), keyword: filters.keyword });
  const handleFilterChange = (key, value) => { setFilters((current) => ({ ...current, [key]: value })); setPage(0); };
  const clearFilters = () => { setFilters(DEFAULT_FILTERS); setPage(0); };

  // Mở form thêm mới hoặc chỉnh sửa mã giảm giá.
  const openForm = (discount = null) => { setSelectedDiscount(discount); setIsFormModalOpen(true); };
  const openDelete = (discount) => { setSelectedDiscount(discount); setIsDeleteModalOpen(true); };

  // Xóa mã giảm giá đã chọn và tải lại danh sách.
  const handleDelete = async () => {
    try {
      setIsSubmitting(true);
      const response = await DiscountService.deleteDiscount(selectedDiscount.id);
      const isSuccess = response?.success !== undefined ? response.success : response?.data?.success;
      if (isSuccess) { toast.success('Xóa mã giảm giá thành công'); setIsDeleteModalOpen(false); fetchDiscounts(); }
    } catch (error) {
      toast.error(error.response?.data?.message || 'Lỗi khi xóa mã giảm giá');
    } finally { setIsSubmitting(false); }
  };

  // Gửi dữ liệu tạo/cập nhật mã giảm giá và tải lại danh sách.
  const handleSaveDiscount = async (data) => {
    try {
      setIsSubmitting(true);
      const response = selectedDiscount
        ? await DiscountService.updateDiscount(selectedDiscount.id, data)
        : await DiscountService.createDiscount(data);
      const isSuccess = response?.success !== undefined ? response.success : response?.data?.success;
      if (isSuccess) { toast.success(selectedDiscount ? 'Cập nhật thành công' : 'Thêm mới thành công'); setIsFormModalOpen(false); fetchDiscounts(); }
    } catch (error) {
      toast.error(error.response?.data?.message || 'Có lỗi xảy ra');
    } finally { setIsSubmitting(false); }
  };

  return {
    // Dữ liệu và phân trang
    discounts, discountTypes, loading, page, setPage, limit, setLimit, totalPages, totalElements,
    // Bộ lọc và modal
    filters, isFilterOpen, setIsFilterOpen, isFormModalOpen, setIsFormModalOpen,
    isDeleteModalOpen, setIsDeleteModalOpen, selectedDiscount, isSubmitting,
    // Các hàm xử lý
    handleSearch, handleFilterChange, clearFilters, openForm, openDelete, handleDelete, handleSaveDiscount,
  };
}
