import { useState, useEffect, useCallback } from 'react';
import { useSearchParams } from 'react-router-dom';
import { toast } from 'react-hot-toast';
import OriginService from '../../../../services/OriginService';
import useConfirmDialog from '../../../../hooks/useConfirmDialog';

// Hook xử lý module Thuộc tính sản phẩm: tải dữ liệu, tìm kiếm, phân trang và CRUD.
export default function useAttributeManagement({ service, isBrand = false }) {
  const { requestConfirm, confirmDialogProps } = useConfirmDialog();
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [searchParams, setSearchParams] = useSearchParams();
  const page = parseInt(searchParams.get('page') || '0', 10);
  const limit = parseInt(searchParams.get('limit') || '10', 10);
  const searchKeyword = searchParams.get('keyword') || '';

  const [search, setSearch] = useState(searchKeyword);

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
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [editingId, setEditingId] = useState(null);
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [origins, setOrigins] = useState([]);
  const [formData, setFormData] = useState({ name: '', slug: '', originId: '' });
  const [errors, setErrors] = useState({});

  const fetchItems = useCallback(async () => {
    try {
      setLoading(true);
      //nếu có searchKeyword
      const res = searchKeyword
        ? await service.search(searchKeyword, page, limit)
        : await service.getAll(page, limit);
      const data = res?.data || [];
      const content = data.data || [];
      
      setItems(Array.isArray(content) ? content : []);
      setTotalPages(data.totalPages || 0);
      setTotalElements(data.totalElements || 0);
    } catch (error) {
      console.error(error);
      toast.error('Lỗi khi tải dữ liệu');
    } finally {
      setLoading(false);
    }
  }, [searchKeyword, page, limit, service]);

  useEffect(() => {
    // eslint-disable-next-line react-hooks/set-state-in-effect
    fetchItems();
  }, [fetchItems]);

  useEffect(() => {
    if (!isBrand) return;

    OriginService.getAll(0, 100)
      .then((res) => {
        const content = res?.data?.data;
        setOrigins(Array.isArray(content) ? content : []);
      })
      .catch((error) => {
        console.error(error);
        toast.error('Không thể tải danh sách quốc gia');
      });
  }, [isBrand]);

  const handleSearch = (e) => {
    if (e) e.preventDefault();
    setSearchParams(prev => {
      prev.set('page', '0');
      prev.set('keyword', search);
      return prev;
    });
  };

  const openAddModal = () => {
    setFormData({ name: '', slug: '', originId: '' });
    setErrors({});
    setEditingId(null);
    setIsModalOpen(true);
  };

  const openEditModal = (item) => {
    setEditingId(item.id);
    setFormData({
      name: item.name || '',
      slug: item.slug || '',
      originId: item.origin?.id || ''
    });
    setErrors({});
    setIsModalOpen(true);
  };

  const handleSoftDelete = async (id) => {
    const confirmed = await requestConfirm({
      title: 'Xóa thuộc tính',
      message: 'Bạn có chắc muốn xóa bản ghi này?',
      confirmText: 'Xóa',
      variant: 'danger',
    });
    if (!confirmed) return;
    try {
      await service.delete(id);
      toast.success('Xóa thành công');
      fetchItems();
    } catch (error) {
      console.error(error);
      toast.error('Lỗi khi xóa dữ liệu');
    }
  };

  const handleFormChange = (event) => {
    const { name, value } = event.target;
    setFormData((current) => ({ ...current, [name]: value }));
    setErrors((current) => ({ ...current, [name]: undefined }));
  };

  // VALIDATE FORM: Kiểm tra tên thuộc tính và quốc gia của thương hiệu trước khi lưu.
  const onSubmitForm = async (event) => {
    event.preventDefault();
    const validationErrors = {};
    if (!formData.name.trim()) validationErrors.name = 'Vui lòng nhập tên';
    if (isBrand && !formData.originId) validationErrors.originId = 'Vui lòng chọn quốc gia';
    if (Object.keys(validationErrors).length > 0) {
      setErrors(validationErrors);
      return;
    }

    try {
      setIsSubmitting(true);
      const slug = (formData.slug || formData.name)
        .normalize('NFD')
        .replace(/[\u0300-\u036f]/g, '')
        .replace(/đ/g, 'd')
        .replace(/Đ/g, 'D')
        .toLowerCase()
        .trim()
        .replace(/[^a-z0-9]+/g, '-')
        .replace(/^-|-$/g, '');
      const payload = isBrand
        ? { name: formData.name, slug, originId: formData.originId }
        : { name: formData.name };

      if (editingId) {
        await service.update(editingId, payload);
        toast.success('Cập nhật thành công!');
      } else {
        await service.create(payload);
        toast.success('Thêm mới thành công!');
      }
      
      setIsModalOpen(false);
      fetchItems();
    } catch (error) {
      console.error(error);
      toast.error(error.response?.data?.message || 'Có lỗi xảy ra khi lưu dữ liệu');
    } finally {
      setIsSubmitting(false);
    }
  };

  return {
    items,
    loading,
    search,
    setSearch,
    page,
    setPage,
    limit,
    setLimit,
    totalPages,
    totalElements,
    isModalOpen,
    setIsModalOpen,
    editingId,
    isSubmitting,
    formData,
    errors,
    handleFormChange,
    handleSearch,
    openAddModal,
    openEditModal,
    handleSoftDelete,
    onSubmitForm,
    origins,
    confirmDialogProps,
  };
}
