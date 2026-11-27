import { useCallback, useEffect, useMemo, useState } from 'react';
import toast from 'react-hot-toast';
import CategoryService from '../../../../services/CategoryService';
import useConfirmDialog from '../../../../hooks/useConfirmDialog';

const EMPTY_FORM = { name: '', parentId: '' };
const extractPage = (response) => response?.data ?? response ?? {};

// Hook xử lý module Quản lý danh mục: tải dữ liệu, phân trang, CRUD, validation và modal.
export default function useCategoryManagement() {
  const { requestConfirm, confirmDialogProps } = useConfirmDialog();
  // State lưu danh sách danh mục và thông tin phân trang.
  const [categories, setCategories] = useState([]);
  const [loading, setLoading] = useState(true);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);

  // State quản lý form thêm/sửa và danh mục đang chọn.
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [editingCategory, setEditingCategory] = useState(null);
  const [formData, setFormData] = useState(EMPTY_FORM);
  const [errors, setErrors] = useState({});
  const [isSubmitting, setIsSubmitting] = useState(false);

  // Tải danh sách danh mục theo trang hiện tại.
  const fetchCategories = useCallback(async () => {
    try {
      setLoading(true);
      const response = await CategoryService.getAll(page, 20);
      const pageResult = extractPage(response);
      setCategories(Array.isArray(pageResult.data) ? pageResult.data : []);
      setTotalPages(pageResult.totalPages || 0);
      setTotalElements(pageResult.totalElements || 0);
    } catch (error) {
      console.error(error);
      toast.error(error.response?.data?.message || 'Không thể tải danh sách danh mục');
    } finally { setLoading(false); }
  }, [page]);

  // Tải lại danh mục khi chuyển trang.
  useEffect(() => {
    // eslint-disable-next-line react-hooks/set-state-in-effect
    fetchCategories();
  }, [fetchCategories]);

  const categoryNameById = useMemo(() => new Map(categories.map((category) => [category.id, category.name])), [categories]);

  // Mở form tạo mới danh mục.
  const openCreateModal = () => { setEditingCategory(null); setFormData(EMPTY_FORM); setErrors({}); setIsModalOpen(true); };
  // Mở form chỉnh sửa và đổ dữ liệu danh mục đã chọn.
  const openEditModal = (category) => { setEditingCategory(category); setFormData({ name: category.name || '', parentId: category.parentId || '' }); setErrors({}); setIsModalOpen(true); };
  const closeModal = () => { if (isSubmitting) return; setIsModalOpen(false); setEditingCategory(null); setFormData(EMPTY_FORM); setErrors({}); };
  const handleChange = (event) => { const { name, value } = event.target; setFormData((current) => ({ ...current, [name]: value })); setErrors((current) => ({ ...current, [name]: undefined })); };

  // VALIDATE FORM: Kiểm tra tên và quan hệ danh mục cha trước khi lưu.
  const validate = () => {
    const nextErrors = {};
    const normalizedName = formData.name.trim();
    if (!normalizedName) nextErrors.name = 'Vui lòng nhập tên danh mục';
    else if (normalizedName.length > 100) nextErrors.name = 'Tên danh mục không vượt quá 100 ký tự';
    if (editingCategory && formData.parentId === editingCategory.id) nextErrors.parentId = 'Danh mục không thể là cha của chính nó';
    setErrors(nextErrors);
    return Object.keys(nextErrors).length === 0;
  };

  // Gửi dữ liệu tạo/cập nhật danh mục và tải lại danh sách.
  const handleSubmit = async (event) => {
    event.preventDefault();
    if (!validate()) return;
    const payload = { name: formData.name.trim(), parentId: formData.parentId || null };
    try {
      setIsSubmitting(true);
      if (editingCategory) { await CategoryService.update(editingCategory.id, payload); toast.success('Cập nhật danh mục thành công'); }
      else { await CategoryService.create(payload); toast.success('Tạo danh mục thành công'); }
      setIsModalOpen(false); setEditingCategory(null); setFormData(EMPTY_FORM); setErrors({});
      await fetchCategories();
    } catch (error) {
      console.error(error);
      toast.error(error.response?.data?.message || 'Không thể lưu danh mục');
    } finally { setIsSubmitting(false); }
  };

  // Xác nhận xóa danh mục và cập nhật lại trang hiện tại.
  const handleDelete = async (category) => {
    const confirmed = await requestConfirm({
      title: "Xóa danh mục",
      message: `Bạn có chắc muốn xóa danh mục "${category.name}"?`,
      confirmText: "Xóa",
      variant: "danger",
    });
    if (!confirmed) return;
    try {
      await CategoryService.delete(category.id);
      toast.success("Xóa danh mục thành công");
      if (categories.length === 1 && page > 0)
        setPage((current) => current - 1);
      else await fetchCategories();
    } catch (error) {
      console.error(error);
      toast.error(error.response?.data?.message || "Không thể xóa danh mục");
    }
  };

  return {
    // Dữ liệu và phân trang
    categories, categoryNameById, loading, page, setPage, totalPages, totalElements,
    // Form và modal
    isModalOpen, editingCategory, formData, errors, isSubmitting,
    // Các hàm xử lý
    openCreateModal, openEditModal, closeModal, handleChange, handleSubmit, handleDelete, confirmDialogProps,
  };
}
