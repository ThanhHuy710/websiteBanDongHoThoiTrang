import { Plus, Edit2, Trash2, Search, Truck } from 'lucide-react';
import SupplierFormModal from './components/SupplierFormModal';
import Pagination from '../../../components/ui/Pagination';
import ConfirmModal from '../../../components/ui/ConfirmModal';
import useSupplierManagement from './hooks/useSupplierManagement';

const SupplierList = () => {
  // Lấy dữ liệu và handler từ hook quản lý nhà cung cấp.
  const {
    suppliers, loading, searchKeyword, setSearchKeyword, currentPage, setCurrentPage,
    pageSize, setPageSize, totalPages, totalElements, isModalOpen, selectedSupplier,
    handleSearch, handleOpenModal, handleCloseModal, handleSave, handleDelete, confirmDialogProps,
  } = useSupplierManagement();

  return (
    <div className="flex flex-col h-[calc(100vh-2rem)] space-y-4 relative overflow-hidden text-sm">
      {/* Header & Search */}
      <div className="shrink-0 bg-white rounded-xl shadow-sm p-4 border border-gray-100">
        <div className="flex flex-col xl:flex-row items-center justify-between gap-4">
          <div className="flex items-center gap-3 w-full xl:w-1/4">
            <div className="w-10 h-10 bg-gold/10 text-gold rounded-xl flex items-center justify-center">
              <Truck size={20} strokeWidth={2.5} />
            </div>
            <div>
              <h2 className="text-xl font-bold text-primary">Quản lý Nhà Cung Cấp</h2>
              <p className="text-sm text-gray-500 font-sans">Danh sách các nhà cung cấp</p>
            </div>
          </div>

          <form onSubmit={handleSearch} className="flex flex-1 flex-col md:flex-row gap-4 w-full xl:w-3/4 items-center justify-between">
            <div className="flex justify-center flex-1 w-full">
              <div className="relative w-full max-w-md">
                <Search className="absolute left-4 top-1/2 -translate-y-1/2 text-slate-400" size={18} />
                <input
                  type="text"
                  placeholder="Tìm tên, SĐT, Email, Địa chỉ..."
                  value={searchKeyword}
                  onChange={(e) => setSearchKeyword(e.target.value)}
                  className="w-full pl-11 pr-4 py-2.5 border-2 border-slate-300 bg-slate-50 rounded-full focus:outline-none focus:ring-4 focus:ring-primary/10 focus:border-primary focus:bg-white transition-all text-sm font-medium text-slate-700"
                />
              </div>
            </div>

            <div className="flex flex-wrap md:flex-nowrap gap-3 shrink-0 w-full md:w-auto justify-end">
              <button type="button" onClick={() => handleOpenModal()} className="flex items-center gap-2 px-5 py-2.5 bg-primary text-white rounded-lg hover:bg-slate-800 transition-all font-semibold text-sm outline-none shadow-sm">
                <Plus size={18} />
                Thêm mới
              </button>
            </div>
          </form>
        </div>
      </div>

      <div className="flex-1 bg-white rounded-xl shadow-sm border border-slate-200 flex flex-col overflow-hidden relative">
        <div className="flex-1 overflow-auto rounded-xl border border-gray-100">
          <table className="w-full text-left border-collapse">
            <thead className="bg-slate-50 text-sm text-gray-600 font-sans border-b border-gray-200">
              <tr>
                <th className="py-4 px-5 font-semibold">Tên nhà cung cấp</th>
                <th className="py-4 px-5 font-semibold">Số điện thoại</th>
                <th className="py-4 px-5 font-semibold">Email</th>
                <th className="py-4 px-5 font-semibold">Địa chỉ</th>
                <th className="py-4 px-5 font-semibold text-center">Thao tác</th>
              </tr>
            </thead>
            <tbody className="text-sm font-sans divide-y divide-gray-100">
              {loading ? (
                <tr>
                  <td colSpan="5" className="p-8 text-center text-gray-500">Đang tải dữ liệu...</td>
                </tr>
              ) : suppliers.length === 0 ? (
                <tr>
                  <td colSpan="5" className="p-8 text-center text-gray-500">Không có nhà cung cấp nào.</td>
                </tr>
              ) : (
                suppliers.map((item) => (
                  <tr key={item.id} className="hover:bg-slate-50/80 transition-colors">
                    <td className="py-3 px-5 font-medium text-primary">{item.name}</td>
                    <td className="py-3 px-5 text-gray-600">{item.phoneNumber || '---'}</td>
                    <td className="py-3 px-5 text-gray-600">{item.email || '---'}</td>
                    <td className="py-3 px-5 text-gray-600 truncate max-w-xs">{item.address || '---'}</td>
                    <td className="py-3 px-5 flex justify-center gap-3">
                      <button
                        onClick={() => handleOpenModal(item)}
                        className="text-blue-600 hover:text-blue-800 transition-colors"
                        title="Sửa"
                      >
                        <Edit2 size={18} />
                      </button>
                      <button
                        onClick={() => handleDelete(item.id)}
                        className="text-danger hover:text-red-800 transition-colors"
                        title="Xóa"
                      >
                        <Trash2 size={18} />
                      </button>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>

        {/* Pagination */}
        <div className="shrink-0 p-4 border-t border-slate-200 bg-white">
          <Pagination
            currentPage={currentPage}
            totalPages={totalPages}
            totalElements={totalElements}
            limit={pageSize}
            onChangePage={setCurrentPage}
            onChangeLimit={setPageSize}
          />
        </div>
      </div>

      <SupplierFormModal
        isOpen={isModalOpen}
        onClose={handleCloseModal}
        onSave={handleSave}
        supplier={selectedSupplier}
      />

      {/* Modal xác nhận xóa nhà cung cấp */}
      <ConfirmModal {...confirmDialogProps} />
    </div>
  );
};

export default SupplierList;
