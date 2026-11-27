import { useState, useEffect, useCallback } from 'react';
import { useSearchParams } from 'react-router-dom';
import { toast } from 'react-hot-toast';
import UserService from '../../../../services/UserService';
import BranchService from '../../../../services/BranchService';

// Hook xử lý module Người dùng: tải danh sách, lọc, phân trang và cập nhật tài khoản.
export default function useUserManagement() {
  const [users, setUsers] = useState([]);
  const [branches, setBranches] = useState([]);
  const [loading, setLoading] = useState(true);
  const [search, setSearch] = useState('');
  
  // Advanced filters state
  const [filters, setFilters] = useState({
    roles: [],
    isActives: []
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
  const [isDetailModalOpen, setIsDetailModalOpen] = useState(false);
  const [isFormModalOpen, setIsFormModalOpen] = useState(false);
  const [isStatusModalOpen, setIsStatusModalOpen] = useState(false);
  const [isDeleteModalOpen, setIsDeleteModalOpen] = useState(false);
  
  const [selectedUser, setSelectedUser] = useState(null);
  const [isSubmitting, setIsSubmitting] = useState(false);

  const fetchUsers = useCallback(async () => {
    try {
      setLoading(true);
      const isSearchActive = search !== '' || filters.roles.length > 0 || filters.isActives.length > 0;
      let res;
      if (isSearchActive) {
        res = await UserService.advancedSearch(search, filters.isActives, filters.roles, page, limit);
      } else {
        res = await UserService.getAll(page, limit);
      }
      
      const data = res?.data || [];
      const content = data.data || [];
      setUsers(Array.isArray(content) ? content : []);
      setTotalPages(data.totalPages || 0);
      setTotalElements(data.totalElements || 0);
    } catch (error) {
      console.error("Lỗi fetchUsers:", error);
      toast.error('Lỗi khi tải danh sách người dùng');
    } finally {
      setLoading(false);
    }
  }, [page, limit, search, filters]);

  const handleFilterChange = (field, value) => {
    setFilters(prev => {
      const currentValues = prev[field] || [];
      const newValues = currentValues.includes(value)
        ? currentValues.filter(item => item !== value)
        : [...currentValues, value];
      return { ...prev, [field]: newValues };
    });
    setPage(0);
  };

  const clearFilters = () => {
    setFilters({ roles: [], isActives: [] });
    setSearch('');
    setPage(0);
  };

  const fetchBranches = useCallback(async () => {
    try {
      const res = await BranchService.getAll(0, 100);
      const data = res?.data || [];
      const content = data.data || [];
      setBranches(Array.isArray(content) ? content : []);
    } catch (error) {
      console.error("Lỗi fetchBranches:", error);
    }
  }, []);

  useEffect(() => {
    // eslint-disable-next-line react-hooks/set-state-in-effect
    fetchUsers();
  }, [fetchUsers]);

  useEffect(() => {
    // eslint-disable-next-line react-hooks/set-state-in-effect
    fetchBranches();
  }, [fetchBranches]);

  const handleSearch = (e) => {
    e.preventDefault();
    setPage(0);
    // fetchUsers is automatically called due to dependency on page=0
  };

  const handleToggleStatus = async () => {
    if (!selectedUser) return;
    try {
      setIsSubmitting(true);
      await UserService.lockUser(selectedUser.id);
      toast.success(`Đã ${selectedUser.isActive !== false ? 'khóa' : 'mở khóa'} tài khoản thành công!`);
      
      setUsers(users.map(u =>
        u.id === selectedUser.id ? { ...u, isActive: u.isActive !== false ? false : true } : u
      ));
    } catch (error) {
      console.error(error);
      toast.error('Có lỗi xảy ra khi cập nhật trạng thái');
    } finally {
      setIsSubmitting(false);
      setIsStatusModalOpen(false);
      setSelectedUser(null);
    }
  };

  const handleDelete = async () => {
    if (!selectedUser) return;
    try {
      setIsSubmitting(true);
      await UserService.delete(selectedUser.id);
      toast.success('Đã xóa người dùng thành công!');
      fetchUsers();
    } catch (error) {
      console.error(error);
      toast.error('Lỗi khi xóa người dùng');
    } finally {
      setIsSubmitting(false);
      setIsDeleteModalOpen(false);
      setSelectedUser(null);
    }
  };

  const handleSaveUser = async (formData) => {
    if (!selectedUser?.id) {
      toast.error('Chỉ có thể cập nhật tài khoản đã tồn tại');
      return;
    }
    try {
      setIsSubmitting(true);
      const { role, ...userUpdateData } = formData;
      await UserService.update(selectedUser.id, userUpdateData);
      if (role && role !== selectedUser.role) {
        await UserService.updateRole(selectedUser.id, role);
      }
      toast.success('Cập nhật người dùng thành công!');
      setIsFormModalOpen(false);
      setSelectedUser(null);
      fetchUsers();
    } catch (error) {
      console.error(error);
      toast.error(error.response?.data?.message || 'Có lỗi xảy ra khi lưu dữ liệu');
    } finally {
      setIsSubmitting(false);
    }
  };

  // UI Handlers
  const openDetail = (user) => {
    setSelectedUser(user);
    setIsDetailModalOpen(true);
  };

  const openForm = (user) => {
    if (!user?.id) return;
    setSelectedUser(user);
    setIsFormModalOpen(true);
  };

  const openToggleStatus = (user) => {
    setSelectedUser(user);
    setIsStatusModalOpen(true);
  };

  const openDelete = (user) => {
    setSelectedUser(user);
    setIsDeleteModalOpen(true);
  };

  return {
    users,
    branches,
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
    isDetailModalOpen,
    setIsDetailModalOpen,
    isFormModalOpen,
    setIsFormModalOpen,
    isStatusModalOpen,
    setIsStatusModalOpen,
    isDeleteModalOpen,
    setIsDeleteModalOpen,
    selectedUser,
    isSubmitting,
    handleSearch,
    handleToggleStatus,
    handleDelete,
    handleSaveUser,
    openDetail,
    openForm,
    openToggleStatus,
    openDelete
  };
}
