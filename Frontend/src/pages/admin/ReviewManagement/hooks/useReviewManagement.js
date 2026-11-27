import { useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import toast from 'react-hot-toast';
import ReviewService from '../../../../services/ReviewService';
import { useAuth } from '../../../../contexts/AuthContext';

const DEFAULT_FILTERS = { keyword: '', rating: '', sortDirection: 'desc' };

// Hook xử lý module Quản lý đánh giá: tải dữ liệu, lọc, phân trang, xóa và modal.
export default function useReviewManagement() {
  const { user } = useAuth();
  // State lưu danh sách đánh giá, trạng thái tải và phân trang.
  const [reviews, setReviews] = useState([]);
  const [loading, setLoading] = useState(true);
  const [searchParams, setSearchParams] = useSearchParams();
  const page = parseInt(searchParams.get('page') || '0', 10);
  const limit = parseInt(searchParams.get('limit') || '10', 10);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);

  // State quản lý bộ lọc và modal xác nhận xóa.
  const [filters, setFilters] = useState({ ...DEFAULT_FILTERS, keyword: searchParams.get('keyword') || '' });
  const [isFilterOpen, setIsFilterOpen] = useState(false);
  const [isDeleteModalOpen, setIsDeleteModalOpen] = useState(false);
  const [selectedReview, setSelectedReview] = useState(null);
  const [isSubmitting, setIsSubmitting] = useState(false);

  // Tải danh sách đánh giá theo bộ lọc và trang hiện tại.
  const fetchReviews = async () => {
    try {
      setLoading(true);
      const hasFilter = filters.keyword || filters.rating || filters.sortDirection !== 'desc';
      const response = hasFilter
        ? await ReviewService.advancedSearch({ ...filters, page, size: limit })
        : await ReviewService.getAllReviewsAdmin(page, limit);
      const json = response.data?.success !== undefined ? response.data : response;
      if (json?.success) {
        const pageResult = json.data;
        setReviews(Array.isArray(pageResult) ? pageResult : (pageResult?.data || []));
        setTotalPages(pageResult?.totalPages || 0);
        setTotalElements(pageResult?.totalElements || 0);
      }
    } catch { toast.error('Lỗi khi tải danh sách đánh giá'); }
    finally { setLoading(false); }
  };

  // Tải lại danh sách khi phân trang hoặc bộ lọc lựa chọn thay đổi.
  useEffect(() => {
    // eslint-disable-next-line react-hooks/set-state-in-effect
    fetchReviews();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [page, limit, filters.rating, filters.sortDirection]);

  const setPage = (newPage) => setSearchParams({ page: newPage.toString(), limit: limit.toString(), keyword: filters.keyword });
  const setLimit = (newLimit) => setSearchParams({ page: '0', limit: newLimit.toString(), keyword: filters.keyword });
  // Áp dụng từ khóa tìm kiếm và đưa phân trang về trang đầu.
  const handleSearch = (event) => { event.preventDefault(); setSearchParams({ page: '0', limit: limit.toString(), keyword: filters.keyword }); fetchReviews(); };
  const handleFilterChange = (key, value) => { setFilters((current) => ({ ...current, [key]: value })); setPage(0); };
  const clearFilters = () => { setFilters(DEFAULT_FILTERS); setPage(0); };
  const openDelete = (review) => { setSelectedReview(review); setIsDeleteModalOpen(true); };

  // Xóa đánh giá đã chọn và tải lại danh sách.
  const handleDelete = async () => {
    try {
      setIsSubmitting(true);
      const response = await ReviewService.deleteReview(user?.id, selectedReview.id);
      const isSuccess = response?.success !== undefined ? response.success : response?.data?.success;
      if (isSuccess) { toast.success('Xóa đánh giá thành công'); setIsDeleteModalOpen(false); fetchReviews(); }
    } catch (error) { toast.error(error.response?.data?.message || 'Lỗi khi xóa đánh giá'); }
    finally { setIsSubmitting(false); }
  };

  return {
    // Dữ liệu và phân trang
    reviews, loading, page, setPage, limit, setLimit, totalPages, totalElements,
    // Bộ lọc và modal
    filters, isFilterOpen, setIsFilterOpen, isDeleteModalOpen, setIsDeleteModalOpen,
    selectedReview, isSubmitting,
    // Các hàm xử lý
    handleSearch, handleFilterChange, clearFilters, openDelete, handleDelete,
  };
}
