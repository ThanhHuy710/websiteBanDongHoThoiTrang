import { Tag, Plus, Edit, Trash2 } from 'lucide-react';
import LoadingSpinner from '../../../components/ui/LoadingSpinner';
import Button from '../../../components/ui/Button';
import Modal from '../../../components/ui/Modal';
import DiscountFormModal from './components/DiscountFormModal';
import Pagination from '../../../components/ui/Pagination';
import DiscountFilterSidebar from './components/DiscountFilterSidebar';
import { Search, SlidersHorizontal } from 'lucide-react';
import useDiscountManagement from './hooks/useDiscountManagement';

//trang chính
export default function DiscountList() {
  // Lấy dữ liệu và handler từ hook quản lý mã giảm giá.
  const {
    discounts, discountTypes, loading, page, setPage, limit, setLimit, totalPages, totalElements,
    filters, isFilterOpen, setIsFilterOpen, isFormModalOpen, setIsFormModalOpen,
    isDeleteModalOpen, setIsDeleteModalOpen, selectedDiscount, isSubmitting,
    handleSearch, handleFilterChange, clearFilters, openForm, openDelete, handleDelete, handleSaveDiscount,
  } = useDiscountManagement();

  const formatCurrency = (value) => {
    return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value);
  };

  return (
    <div className="flex flex-col h-[calc(100vh-2rem)] space-y-4 relative overflow-hidden text-sm">
      {/* Phần tiêu đề, tìm kiếm và thao tác mã giảm giá */}
      <div className="shrink-0 bg-white rounded-xl shadow-sm p-4 border border-gray-100">
        <div className="flex flex-col md:flex-row justify-between items-center gap-4">
          <div className="flex items-center gap-3 md:w-1/3">
            <div className="w-10 h-10 bg-blue-50 text-primary rounded-xl flex items-center justify-center">
              <Tag size={20} strokeWidth={2.5} />
            </div>
            <div>
              <h2 className="text-xl  font-bold text-primary">Quản lý Mã Giảm Giá</h2>
              <p className="text-sm text-gray-500 font-sans">Quản lý các chương trình khuyến mãi</p>
            </div>
          </div>

          <div className="flex justify-center w-full md:w-1/3">
            <form onSubmit={handleSearch} className="relative w-full max-w-md">
              <Search className="absolute left-4 top-1/2 -translate-y-1/2 text-slate-400" size={18} />
              <input
                type="text"
                placeholder="Tìm kiếm mã code..."
                value={filters.keyword}
                onChange={(e) => handleFilterChange('keyword', e.target.value)}
                className="w-full pl-11 pr-4 py-2.5 border-2 border-slate-300 bg-slate-50 rounded-full focus:outline-none focus:ring-4 focus:ring-primary/10 focus:border-primary focus:bg-white transition-all text-sm font-medium text-slate-700"
              />
            </form>
          </div>

          <div className="flex justify-end gap-3 w-full md:w-1/3">
            <Button
              variant="outline"
              className="shrink-0 text-slate-700 border-slate-200 hover:bg-slate-50 rounded-lg"
              onClick={() => setIsFilterOpen(true)}
            >
              <SlidersHorizontal className="w-4 h-4 mr-2 text-primary" /> Bộ lọc
            </Button>
            <Button onClick={() => openForm()} className="shrink-0 bg-primary hover:bg-slate-800 text-white border-none">
              <Plus className="w-4 h-4 mr-2" /> Thêm mới
            </Button>
          </div>
        </div>
      </div>

      {/* Phần bảng danh sách và phân trang */}
      <div className="flex-1 bg-white rounded-xl shadow-sm border border-slate-200 flex flex-col overflow-hidden relative">
        {loading ? (
          <div className="flex-1 flex justify-center items-center py-20">
            <LoadingSpinner />
          </div>
        ) : (
          <div className="overflow-auto flex-1 custom-scrollbar">
            <table className="w-full text-left border-collapse min-w-[800px]">
              <thead className="sticky top-0 bg-slate-50 z-10 shadow-sm">
                <tr className="bg-slate-50 text-sm text-gray-600 font-sans border-b border-gray-200">
                  <th className="py-4 px-5 font-semibold">Loại mã</th>
                  <th className="py-4 px-5 font-semibold">Mã code</th>
                  <th className="py-4 px-5 font-semibold">Giá trị giảm</th>
                  <th className="py-4 px-5 font-semibold">Điều kiện</th>
                  <th className="py-4 px-5 font-semibold">Ngày bắt đầu</th>
                  <th className="py-4 px-5 font-semibold">Ngày kết thúc</th>
                  <th className="py-4 px-5 font-semibold">Trạng thái</th>
                  <th className="py-4 px-5 font-semibold text-center w-36">Thao tác</th>
                </tr>
              </thead>
              <tbody className="text-sm font-sans divide-y divide-gray-100">
                {discounts.length > 0 ? discounts.map((discount) => {
                  const now = new Date();
                  const startDate = new Date(discount.startDate);
                  const endDate = new Date(discount.endDate);

                  let status = "Đang diễn ra";
                  let statusClass = "bg-green-100 text-green-700";

                  if (now < startDate) {
                    status = "Sắp diễn ra";
                    statusClass = "bg-yellow-100 text-yellow-700";
                  } else if (now > endDate) {
                    status = "Đã kết thúc";
                    statusClass = "bg-gray-100 text-gray-700";
                  }

                  return (
                    <tr key={discount.id} className="hover:bg-slate-50/80 transition-colors">
                      <td className="py-3 px-5 text-gray-700 font-medium max-w-[150px]">
                        <span className="bg-blue-50 text-blue-700 px-2 py-1 rounded-md text-xs border border-blue-100 block truncate" title={discount.type?.name}>
                          {discount.type?.name || "Khác"}
                        </span>
                      </td>
                      <td className="py-3 px-5 font-medium text-primary uppercase">{discount.code}</td>
                      <td className="py-3 px-5 text-danger font-bold">
                        {discount.type?.name?.includes("%")
                          ? `${discount.discountValue}%`
                          : formatCurrency(discount.discountValue)}
                      </td>
                      <td className="py-3 px-5 text-gray-600 text-xs">
                        {discount.minOrderValue ? <div className="text-primary font-medium">Đơn tối thiểu: {formatCurrency(discount.minOrderValue)}</div> : 'Không có'}
                        {discount.maxDiscountAmount && <div className="text-orange-600 mt-0.5">Giảm tối đa: {formatCurrency(discount.maxDiscountAmount)}</div>}
                      </td>
                      <td className="py-3 px-5 text-gray-600">{startDate.toLocaleDateString('vi-VN')}</td>
                      <td className="py-3 px-5 text-gray-600">{endDate.toLocaleDateString('vi-VN')}</td>
                      <td className="py-3 px-5">
                        <span className={`px-2.5 py-1 rounded-full text-xs font-semibold ${statusClass}`}>
                          {status}
                        </span>
                      </td>
                      <td className="py-3 px-5 text-center">
                        <div className="flex justify-center items-center gap-1">
                          <button
                            onClick={() => openForm(discount)}
                            className="p-1.5 text-blue-600 hover:bg-blue-50 rounded-lg transition-colors"
                            title="Chỉnh sửa"
                          >
                            <Edit size={16} />
                          </button>
                          <button
                            onClick={() => openDelete(discount)}
                            className="p-1.5 text-danger hover:bg-red-50 rounded-lg transition-colors"
                            title="Xóa"
                          >
                            <Trash2 size={16} />
                          </button>
                        </div>
                      </td>
                    </tr>
                  );
                }) : (
                  <tr>
                    <td colSpan="8" className="py-16 text-center">
                      <div className="flex flex-col items-center justify-center text-gray-400">
                        <Tag size={48} strokeWidth={1} className="mb-4 text-gray-300" />
                        <p className="text-base font-medium">Không tìm thấy mã giảm giá nào</p>
                      </div>
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        )}

        <div className="shrink-0 p-4 border-t border-slate-200 bg-white">
          <Pagination
            currentPage={page}
            totalPages={totalPages}
            totalElements={totalElements}
            limit={limit}
            onChangePage={setPage}
            onChangeLimit={setLimit}
          />
        </div>
      </div>

      <DiscountFilterSidebar
        filters={filters}
        handleFilterChange={handleFilterChange}
        isOpen={isFilterOpen}
        onClose={() => setIsFilterOpen(false)}
        clearFilters={clearFilters}
        discountTypes={discountTypes}
      />

      <DiscountFormModal
        isOpen={isFormModalOpen}
        onClose={() => setIsFormModalOpen(false)}
        discount={selectedDiscount}
        onSave={handleSaveDiscount}
        isSubmitting={isSubmitting}
      />

      <Modal
        isOpen={isDeleteModalOpen}
        onClose={() => !isSubmitting && setIsDeleteModalOpen(false)}
        title="Xóa mã giảm giá"
      >
        <div className="py-2">
          <p className="text-gray-700 font-sans text-base">
            Bạn có chắc muốn xóa mã giảm giá <strong className="text-primary">{selectedDiscount?.code}</strong>?
          </p>
        </div>
        <div className="flex justify-end gap-3 mt-6">
          <Button variant="outline" onClick={() => setIsDeleteModalOpen(false)} disabled={isSubmitting}>Hủy bỏ</Button>
          <Button variant="danger" onClick={handleDelete} isLoading={isSubmitting}>Xóa</Button>
        </div>
      </Modal>
    </div>
  );
}
