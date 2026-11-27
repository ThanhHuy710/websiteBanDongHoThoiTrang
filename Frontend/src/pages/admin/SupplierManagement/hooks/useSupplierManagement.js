import { useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { toast } from 'react-hot-toast';
import SupplierService from '../../../../services/SupplierService';
import useConfirmDialog from '../../../../hooks/useConfirmDialog';

// Hook xử lý module Quản lý nhà cung cấp: tải dữ liệu, tìm kiếm, phân trang, CRUD và modal.
export default function useSupplierManagement() {
  const { requestConfirm, confirmDialogProps } = useConfirmDialog();
  // State lưu danh sách, trạng thái tải, tìm kiếm và phân trang.
  const [suppliers, setSuppliers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [searchKeyword, setSearchKeyword] = useState('');
  const [searchParams, setSearchParams] = useSearchParams();
  const currentPage = parseInt(searchParams.get('page') || '0', 10);
  const pageSize = parseInt(searchParams.get('limit') || '10', 10);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);

  // State quản lý modal và nhà cung cấp đang được chọn.
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [selectedSupplier, setSelectedSupplier] = useState(null);

  const setCurrentPage = (newPage) => setSearchParams((current) => { current.set('page', newPage); return current; });
  const setPageSize = (newLimit) => setSearchParams((current) => { current.set('limit', newLimit); current.set('page', 0); return current; });

  // Tải danh sách nhà cung cấp theo từ khóa và trang hiện tại.
  const fetchSuppliers = async () => {
    try {
      setLoading(true);
      const response = searchKeyword.trim()
        ? await SupplierService.searchSuppliers(searchKeyword, currentPage, pageSize)
        : await SupplierService.getAllSuppliers(currentPage, pageSize);
      const pageResult = response?.data || response;
      setSuppliers(pageResult.data || []);
      setTotalPages(pageResult.totalPages || 0);
      setTotalElements(pageResult.totalElements || 0);
    } catch {
      toast.error('Lỗi khi tải danh sách nhà cung cấp');
    } finally { setLoading(false); }
  };

  // Tải lại danh sách khi phân trang thay đổi.
  useEffect(() => {
    // eslint-disable-next-line react-hooks/set-state-in-effect
    fetchSuppliers();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [currentPage, pageSize]);

  // Áp dụng từ khóa tìm kiếm và đưa phân trang về trang đầu.
  const handleSearch = (event) => { event.preventDefault(); setCurrentPage(0); fetchSuppliers(); };
  const handleOpenModal = (supplier = null) => { setSelectedSupplier(supplier); setIsModalOpen(true); };
  const handleCloseModal = () => { setIsModalOpen(false); setSelectedSupplier(null); };

  // Gửi dữ liệu tạo/cập nhật nhà cung cấp và tải lại danh sách.
  const handleSave = async (data) => {
    try {
      if (selectedSupplier) {
        await SupplierService.updateSupplier(selectedSupplier.id, data);
        toast.success('Cập nhật thành công');
      } else {
        await SupplierService.createSupplier(data);
        toast.success('Thêm mới thành công');
      }
      handleCloseModal();
      fetchSuppliers();
    } catch (error) {
      toast.error(error?.response?.data?.message || 'Lỗi khi lưu nhà cung cấp');
    }
  };

  // Xác nhận xóa nhà cung cấp và tải lại danh sách.
  const handleDelete = async (id) => {
    const confirmed = await requestConfirm({ title: 'Xóa nhà cung cấp', message: 'Bạn có chắc muốn xóa nhà cung cấp này?', confirmText: 'Xóa', variant: 'danger' });
    if (!confirmed) return;
    try {
      await SupplierService.deleteSupplier(id);
      toast.success('Xóa thành công');
      fetchSuppliers();
    } catch { toast.error('Lỗi khi xóa nhà cung cấp'); }
  };

  return {
    // Dữ liệu và phân trang
    suppliers, loading, searchKeyword, setSearchKeyword, currentPage, setCurrentPage,
    pageSize, setPageSize, totalPages, totalElements,
    // Modal và thao tác
    isModalOpen, selectedSupplier, handleSearch, handleOpenModal, handleCloseModal,
    handleSave, handleDelete, confirmDialogProps,
  };
}
