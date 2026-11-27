import { Edit3, FolderTree, Plus, Trash2, X } from "lucide-react";
import Button from "../../../components/ui/Button";
import LoadingSpinner from "../../../components/ui/LoadingSpinner";
import Pagination from "../../../components/ui/Pagination";
import ConfirmModal from "../../../components/ui/ConfirmModal";
import useCategoryManagement from './hooks/useCategoryManagement';

//danh mục sản phẩm
const CategoryList = () => {
  // Lấy dữ liệu và handler từ hook quản lý danh mục.
  const {
    categories, categoryNameById, loading, page, setPage, totalPages, totalElements,
    isModalOpen, editingCategory, formData, errors, isSubmitting,
    openCreateModal, openEditModal, closeModal, handleChange, handleSubmit, handleDelete, confirmDialogProps,
  } = useCategoryManagement();

  return (
    <div className="flex flex-col h-[calc(100vh-2rem)] space-y-4 relative overflow-hidden text-sm">
      {/* Phần tiêu đề và nút thêm danh mục */}
      <div className="shrink-0 bg-white rounded-xl shadow-sm p-4 border border-gray-100">
        <div className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
          <div>
            <h1 className="flex items-center gap-3 text-2xl font-bold text-primary">
              <FolderTree className="text-gold" />
              Quản lý danh mục
            </h1>
            <p className="mt-1 text-sm text-gray-500">
              Phân loại đồng hồ, phụ kiện và các danh mục con.
            </p>
          </div>
          <div className="flex gap-2">
            <Button type="button" onClick={openCreateModal}>
              <Plus size={17} className="mr-2" />
              Thêm danh mục
            </Button>
          </div>
        </div>
      </div>

      {/* Phần bảng danh mục và phân trang */}
      <div className="flex flex-1 flex-col overflow-hidden rounded-xl border border-slate-200 bg-white shadow-sm">
        {loading ? (
          <div className="flex min-h-64 items-center justify-center">
            <LoadingSpinner />
          </div>
        ) : (
          <div className="flex-1 overflow-auto">
            <table className="w-full min-w-[680px] text-left text-sm">
                <thead className="bg-slate-50 text-xs uppercase tracking-wide text-slate-500">
                  <tr>
                    <th className="px-6 py-4">Tên danh mục</th>
                    <th className="px-6 py-4">Danh mục cha</th>
                    <th className="px-6 py-4">Mã</th>
                    <th className="px-6 py-4 text-right">Thao tác</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-100">
                  {categories.map((category) => (
                    <tr key={category.id} className="transition-colors hover:bg-slate-50">
                      <td className="px-6 py-4 font-semibold text-primary">{category.name}</td>
                      <td className="px-6 py-4 text-slate-600">
                        {category.parentId
                          ? categoryNameById.get(category.parentId) || category.parentId
                          : "Danh mục gốc"}
                      </td>
                      <td className="px-6 py-4 font-mono text-xs text-slate-400">{category.id}</td>
                      <td className="px-6 py-4">
                        <div className="flex justify-end gap-2">
                          <button
                            type="button"
                            onClick={() => openEditModal(category)}
                            className="p-2 text-primary transition-colors hover:bg-slate-100"
                            title="Chỉnh sửa"
                          >
                            <Edit3 size={17} />
                          </button>
                          <button
                            type="button"
                            onClick={() => handleDelete(category)}
                            className="p-2 text-danger transition-colors hover:bg-red-50"
                            title="Xóa"
                          >
                            <Trash2 size={17} />
                          </button>
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>

              {categories.length === 0 && (
                <div className="py-16 text-center text-sm text-slate-500">
                  Chưa có danh mục nào.
                </div>
              )}
            </div>
        )}

        <div className="shrink-0 p-4 border-t border-slate-200 bg-white">
          <Pagination
            currentPage={page}
            totalPages={totalPages}
            totalElements={totalElements}
            limit={20}
            onChangePage={setPage}
            onChangeLimit={() => {}}
          />
        </div>
      </div>

      {/* Modal thêm hoặc chỉnh sửa danh mục */}
      {isModalOpen && (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4">
          <button
            type="button"
            aria-label="Đóng modal"
            className="absolute inset-0 bg-slate-950/50 backdrop-blur-sm"
            onClick={closeModal}
          />
          <div className="relative w-full max-w-lg rounded-luxury bg-white p-6 shadow-2xl">
            <div className="mb-6 flex items-center justify-between border-b border-slate-100 pb-4">
              <h2 className="text-xl font-bold text-primary">
                {editingCategory ? "Cập nhật danh mục" : "Thêm danh mục"}
              </h2>
              <button type="button" onClick={closeModal} className="p-2 text-slate-400 hover:text-primary">
                <X size={20} />
              </button>
            </div>

            <form onSubmit={handleSubmit} className="space-y-5">
              <div>
                <label className="mb-1 block text-sm font-medium text-slate-700">
                  Tên danh mục *
                </label>
                <input
                  name="name"
                  value={formData.name}
                  onChange={handleChange}
                  className={`w-full border px-3 py-2.5 outline-none focus:border-gold ${
                    errors.name ? "border-danger" : "border-slate-300"
                  }`}
                  placeholder="Ví dụ: Phụ kiện"
                />
                {errors.name && <p className="mt-1 text-xs text-danger">{errors.name}</p>}
              </div>

              <div>
                <label className="mb-1 block text-sm font-medium text-slate-700">
                  Danh mục cha
                </label>
                <select
                  name="parentId"
                  value={formData.parentId}
                  onChange={handleChange}
                  className={`w-full border bg-white px-3 py-2.5 outline-none focus:border-gold ${
                    errors.parentId ? "border-danger" : "border-slate-300"
                  }`}
                >
                  <option value="">-- Danh mục gốc --</option>
                  {categories
                    .filter((category) => category.id !== editingCategory?.id)
                    .map((category) => (
                      <option key={category.id} value={category.id}>
                        {category.name}
                      </option>
                    ))}
                </select>
                {errors.parentId && <p className="mt-1 text-xs text-danger">{errors.parentId}</p>}
              </div>

              <div className="flex justify-end gap-3 border-t border-slate-100 pt-5">
                <Button type="button" variant="outline" onClick={closeModal} disabled={isSubmitting}>
                  Hủy
                </Button>
                <Button type="submit" isLoading={isSubmitting}>
                  {editingCategory ? "Lưu thay đổi" : "Tạo danh mục"}
                </Button>
              </div>
            </form>
          </div>
        </div>
      )}
      {/* Modal xác nhận xóa danh mục */}
      <ConfirmModal {...confirmDialogProps} />
    </div>
  );
};

export default CategoryList;
