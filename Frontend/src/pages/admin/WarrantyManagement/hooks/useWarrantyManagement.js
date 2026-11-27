import { useState, useEffect, useCallback } from 'react';
import { useSearchParams } from 'react-router-dom';
import { toast } from 'react-hot-toast';
import WarrantyClaimService from '../../../../services/WarrantyClaimService';
import { useAuth } from '../../../../contexts/AuthContext';

// Hook xử lý module Bảo hành: tải yêu cầu, lọc, xem chi tiết và cập nhật trạng thái.
export default function useWarrantyManagement() {
  const { user } = useAuth();
  const [claims, setClaims] = useState([]);
  const [loading, setLoading] = useState(true);
  const [search, setSearch] = useState('');
  
  // Advanced filters state
  const [filters, setFilters] = useState({
    status: '',
    sortDir: 'DESC'
  });
  const [isFilterOpen, setIsFilterOpen] = useState(false);

  const [searchParams, setSearchParams] = useSearchParams();
  const page = parseInt(searchParams.get('page') || '0', 10);
  const limit = parseInt(searchParams.get('limit') || '10', 10);

  const setPage = (newPage) => {
    setSearchParams(prev => {
      prev.set('page', newPage);
      return prev;
    });
  };

  const setLimit = (newLimit) => {
    setSearchParams(prev => {
      prev.set('limit', newLimit);
      prev.set('page', 0);
      return prev;
    });
  };

  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);

  // Modal states
  const [selectedClaim, setSelectedClaim] = useState(null);
  const [isSubmitting, setIsSubmitting] = useState(false);
  
  // Form states
  const EMPTY_ACTION_FORM = {
    status: '',
    repairSolution: '',
    shippingNote: '',
    estimatedCost: '',
  };
  const [actionForm, setActionForm] = useState(EMPTY_ACTION_FORM);
  const [errors, setErrors] = useState({});

  const fetchClaims = useCallback(async () => {
    try {
      setLoading(true);
      const isSearchActive = search !== '' || filters.status !== '' || filters.sortDir !== 'DESC';
      let res;
      if (isSearchActive) {
        res = await WarrantyClaimService.advancedSearch({
            search, 
            status: filters.status, 
            sortDir: filters.sortDir, 
            page, 
            size: limit
        });
      } else {
        res = await WarrantyClaimService.getAll(page, limit);
      }
      
      const data = res?.data || res || {};
      const content = data.data || [];
      setClaims(Array.isArray(content) ? content : []);
      setTotalPages(data.totalPages || 0);
      setTotalElements(data.totalElements || 0);
    } catch (error) {
      console.error("Lỗi fetchClaims:", error);
      toast.error('Lỗi khi tải danh sách yêu cầu bảo hành');
    } finally {
      setLoading(false);
    }
  }, [page, limit, search, filters]);

  const handleFilterChange = (field, value) => {
    setFilters(prev => ({ ...prev, [field]: value }));
    setPage(0);
  };

  const clearFilters = () => {
    setFilters({ status: '', sortDir: 'DESC' });
    setSearch('');
    setPage(0);
  };

  const handleSearch = (e) => {
    e.preventDefault();
    setPage(0);
    fetchClaims();
  };

  useEffect(() => {
    // eslint-disable-next-line react-hooks/set-state-in-effect
    fetchClaims();
  }, [fetchClaims]);

  const openDetail = (claim) => {
    setSelectedClaim(claim);
    setActionForm({
      status: '',
      repairSolution: claim.repairSolution || '',
      shippingNote: claim.shippingNote || '',
      estimatedCost: claim.estimatedCost ?? '',
    });
    setErrors({});
  };

  const chooseAction = (nextStatus) => {
    setActionForm((current) => ({ ...current, status: nextStatus }));
    setErrors({});
  };

  const handleActionChange = (event) => {
    const { name, value } = event.target;
    setActionForm((current) => ({ ...current, [name]: value }));
    setErrors((current) => ({ ...current, [name]: undefined }));
  };

  // VALIDATE FORM: Kiểm tra trạng thái, hướng xử lý và chi phí trước khi cập nhật phiếu.
  const submitStatus = async (event) => {
    event.preventDefault();
    const nextErrors = {};
    if (!actionForm.status) nextErrors.status = 'Vui lòng chọn thao tác cần thực hiện.';
    if (actionForm.status === 'COMPLETED' && !actionForm.repairSolution.trim()) {
      nextErrors.repairSolution = 'Vui lòng nhập kết quả hoặc phương án sửa chữa.';
    }
    if (actionForm.estimatedCost !== '' && Number(actionForm.estimatedCost) < 0) {
      nextErrors.estimatedCost = 'Chi phí không được âm.';
    }
    setErrors(nextErrors);
    if (Object.keys(nextErrors).length) return;

    try {
      setIsSubmitting(true);
      await WarrantyClaimService.updateStatus(selectedClaim.id, {
        status: actionForm.status,
        repairSolution: actionForm.repairSolution.trim() || null,
        shippingNote: actionForm.shippingNote.trim() || null,
        estimatedCost: actionForm.estimatedCost === '' ? null : Number(actionForm.estimatedCost),
      });
      toast.success(`Đã cập nhật trạng thái bảo hành.`);
      setSelectedClaim(null);
      setActionForm(EMPTY_ACTION_FORM);
      await fetchClaims();
    } catch (error) {
      console.error(error);
      toast.error(error.response?.data?.message || 'Không thể cập nhật trạng thái bảo hành.');
    } finally {
      setIsSubmitting(false);
    }
  };

  return {
    user,
    claims,
    loading,
    search,
    setSearch,
    filters,
    isFilterOpen,
    setIsFilterOpen,
    handleFilterChange,
    clearFilters,
    page,
    setPage,
    limit,
    setLimit,
    totalPages,
    totalElements,
    selectedClaim,
    setSelectedClaim,
    isSubmitting,
    actionForm,
    errors,
    handleSearch,
    openDetail,
    chooseAction,
    handleActionChange,
    submitStatus,
    fetchClaims
  };
}
