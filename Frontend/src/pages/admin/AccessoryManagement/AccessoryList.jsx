import { Edit, PackageOpen, Plus, Search, Trash2 } from 'lucide-react';
import LoadingSpinner from '../../../components/ui/LoadingSpinner';
import Pagination from '../../../components/ui/Pagination';
import ConfirmModal from '../../../components/ui/ConfirmModal';
import AccessoryFormModal from './components/AccessoryFormModal';
import useAccessoryManagement from './hooks/useAccessoryManagement';

const formatCurrency = (value) => `${Number(value || 0).toLocaleString('vi-VN')} đ`;

export default function AccessoryList() {
  const {
    products,
    brands,
    accessoryCategory,
    loading,
    keyword,
    setKeyword,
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
    handleChange,
    setImageUrl,
    openAddModal,
    openEditModal,
    submitForm,
    deleteAccessory,
    confirmDialogProps,
  } = useAccessoryManagement();

  return (
    <div className="flex h-[calc(100vh-2rem)] flex-col space-y-4 overflow-hidden text-sm">
      {/* Phần tiêu đề, tìm kiếm và nút thêm phụ kiện */}
      <div className="shrink-0 rounded-xl border border-gray-100 bg-white p-4 shadow-sm">
        <div className="grid items-center gap-4 xl:grid-cols-[minmax(0,1fr)_minmax(320px,32rem)_minmax(0,1fr)]">
          <div className="flex w-full items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-gold/10 text-gold"><PackageOpen size={20} /></div>
            <div>
              <h1 className="text-xl font-bold text-primary">Quản lý Phụ kiện</h1>
              <p className="text-sm text-gray-500">{accessoryCategory ? `Danh mục: ${accessoryCategory.name}` : 'Đang tìm danh mục Phụ kiện...'}</p>
            </div>
          </div>
          <div className="relative w-full xl:col-start-2">
            <Search className="absolute left-4 top-1/2 -translate-y-1/2 text-slate-400" size={18} />
            <input value={keyword} onChange={(event) => setKeyword(event.target.value)} placeholder="Tìm tên phụ kiện hoặc thương hiệu..." className="w-full rounded-full border-2 border-slate-300 bg-slate-50 py-2.5 pl-11 pr-4 outline-none transition focus:border-primary focus:bg-white focus:ring-4 focus:ring-primary/10" />
          </div>
          <button type="button" onClick={openAddModal} disabled={!accessoryCategory} className="inline-flex items-center justify-center whitespace-nowrap rounded-lg bg-primary px-5 py-2.5 font-semibold text-white shadow-sm transition hover:bg-slate-800 disabled:cursor-not-allowed disabled:opacity-50 xl:col-start-3 xl:justify-self-end">
            <Plus size={18} className="mr-2" />Thêm phụ kiện
          </button>
        </div>
      </div>

      {/* Phần bảng danh sách và phân trang */}
      <div className="relative flex flex-1 flex-col overflow-hidden rounded-xl border border-slate-200 bg-white shadow-sm">
        {loading ? (
          <div className="flex flex-1 items-center justify-center"><LoadingSpinner /></div>
        ) : (
          <div className="flex-1 overflow-auto custom-scrollbar">
            <table className="w-full min-w-[850px] border-collapse text-left">
              <thead className="sticky top-0 z-10 bg-slate-50 shadow-sm">
                <tr className="border-b border-gray-200 text-sm text-gray-600">
                  <th className="w-20 px-5 py-4 font-semibold">Ảnh</th>
                  <th className="min-w-56 px-5 py-4 font-semibold">Tên phụ kiện</th>
                  <th className="px-5 py-4 font-semibold">SKU</th>
                  <th className="px-5 py-4 font-semibold">Thương hiệu</th>
                  <th className="px-5 py-4 font-semibold">Giá bán</th>
                  <th className="px-5 py-4 text-center font-semibold">Tồn kho</th>
                  <th className="w-28 px-5 py-4 text-center font-semibold">Thao tác</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-gray-100">
                {products.length > 0 ? products.map((product) => {
                  const variant = product.variants?.[0] || {};
                  return (
                    <tr key={product.id} className="transition hover:bg-slate-50/80">
                      <td className="px-5 py-3"><div className="flex h-11 w-11 items-center justify-center overflow-hidden rounded-lg border bg-gray-50">{variant.imageUrl ? <img src={variant.imageUrl} alt={product.name} className="h-full w-full object-cover" /> : <PackageOpen className="text-gray-300" />}</div></td>
                      <td className="px-5 py-3 font-bold text-primary">{product.name}</td>
                      <td className="px-5 py-3 text-gray-600">{variant.sku || '--'}</td>
                      <td className="px-5 py-3 text-gray-600">{product.brand?.name || '--'}</td>
                      <td className="px-5 py-3 font-bold text-danger">{formatCurrency(variant.listedPrice)}</td>
                      <td className="px-5 py-3 text-center"><span className="rounded-md bg-slate-100 px-2 py-1 text-xs font-bold text-slate-700">{variant.quantity ?? 0}</span></td>
                      <td className="px-5 py-3"><div className="flex justify-center gap-2"><button type="button" onClick={() => openEditModal(product)} className="rounded-lg p-2 text-blue-600 hover:bg-blue-50" title="Sửa"><Edit size={17} /></button><button type="button" onClick={() => deleteAccessory(product.id)} className="rounded-lg p-2 text-danger hover:bg-red-50" title="Xóa"><Trash2 size={17} /></button></div></td>
                    </tr>
                  );
                }) : (
                  <tr><td colSpan="7" className="py-16 text-center text-gray-400">Không tìm thấy phụ kiện nào.</td></tr>
                )}
              </tbody>
            </table>
          </div>
        )}
        <div className="shrink-0 border-t border-slate-200 bg-white p-4">
          <Pagination currentPage={page} totalPages={totalPages} totalElements={totalElements} limit={limit} onChangePage={setPage} onChangeLimit={setLimit} />
        </div>
      </div>

      {/* Modal thêm hoặc chỉnh sửa phụ kiện */}
      <AccessoryFormModal
        isOpen={isModalOpen}
        onClose={() => setIsModalOpen(false)}
        editingId={editingId}
        isSubmitting={isSubmitting}
        formData={formData}
        errors={errors}
        brands={brands}
        onChange={handleChange}
        onImageChange={setImageUrl}
        onSubmit={submitForm}
      />

      {/* Modal xác nhận ẩn phụ kiện */}
      <ConfirmModal {...confirmDialogProps} />
    </div>
  );
}
