import { Search, FileText, Plus, Edit, Trash2, Eye } from 'lucide-react';
import LoadingSpinner from '../../../components/ui/LoadingSpinner';
import Button from '../../../components/ui/Button';
import Modal from '../../../components/ui/Modal';
import BlogFormModal from './components/BlogFormModal';
import BlogDetailModal from './components/BlogDetailModal';
import Pagination from '../../../components/ui/Pagination';
import useBlogManagement from './hooks/useBlogManagement';

export default function BlogList() {
  // Lấy dữ liệu và handler từ hook quản lý blog.
  const {
    blogs, loading, search, setSearch, page, setPage, limit, setLimit, totalPages, totalElements,
    isFormModalOpen, setIsFormModalOpen, isDeleteModalOpen, setIsDeleteModalOpen,
    isDetailModalOpen, setIsDetailModalOpen, selectedBlog, isSubmitting,
    handleSearch, openForm, openDetail, openDelete, handleDelete, handleSaveBlog,
  } = useBlogManagement();

  return (
    <div className="flex flex-col h-[calc(100vh-2rem)] space-y-4 relative overflow-hidden text-sm">
      {/* Header & Search */}
      <div className="shrink-0 bg-white rounded-xl shadow-sm p-4 border border-gray-100">
        <div className="flex flex-col xl:flex-row items-center justify-between gap-4">
          <div className="flex items-center gap-3 w-full xl:w-1/4">
            <div className="w-10 h-10 bg-gold/10 text-gold rounded-xl flex items-center justify-center">
              <FileText size={20} strokeWidth={2.5} />
            </div>
            <div>
              <h2 className="text-xl font-bold text-primary">Quản lý Bài viết</h2>
              <p className="text-sm text-gray-500 font-sans">Quản lý nội dung tin tức, bài viết</p>
            </div>
          </div>

          <form onSubmit={handleSearch} className="flex flex-1 flex-col md:flex-row gap-4 w-full xl:w-3/4 items-center justify-between">
            <div className="flex justify-center flex-1 w-full">
              <div className="relative w-full max-w-md">
                <Search className="absolute left-4 top-1/2 -translate-y-1/2 text-slate-400" size={18} />
                <input
                  type="text"
                  placeholder="Tìm kiếm tiêu đề..."
                  value={search}
                  onChange={(e) => setSearch(e.target.value)}
                  className="w-full pl-11 pr-4 py-2.5 border-2 border-slate-300 bg-slate-50 rounded-full focus:outline-none focus:ring-4 focus:ring-primary/10 focus:border-primary focus:bg-white transition-all text-sm font-medium text-slate-700"
                />
              </div>
            </div>

            <div className="flex flex-wrap md:flex-nowrap gap-3 shrink-0 w-full md:w-auto justify-end">
              <button type="button" onClick={() => openForm()} className="flex items-center gap-2 px-5 py-2.5 bg-primary text-white rounded-lg hover:bg-slate-800 transition-all font-semibold text-sm outline-none shadow-sm">
                <Plus size={18} />
                Thêm mới
              </button>
            </div>
          </form>
        </div>
      </div>

      <div className="flex-1 bg-white rounded-xl shadow-sm border border-slate-200 flex flex-col overflow-hidden relative">
        {loading ? (
          <div className="flex-1 flex justify-center items-center py-20">
            <LoadingSpinner />
          </div>
        ) : (
          <div className="flex-1 overflow-x-auto rounded-xl border border-gray-100">
            <table className="w-full text-left border-collapse">
              <thead className="sticky top-0 bg-slate-50 text-sm text-gray-600 font-sans border-b border-gray-200 z-10">
                <tr>
                  <th className="py-4 px-5 font-semibold w-24">Hình ảnh</th>
                  <th className="py-4 px-5 font-semibold">Tiêu đề</th>
                  <th className="py-4 px-5 font-semibold">Tác giả</th>
                  <th className="py-4 px-5 font-semibold">Ngày đăng</th>
                  <th className="py-4 px-5 font-semibold text-center w-36">Thao tác</th>
                </tr>
              </thead>
              <tbody className="text-sm font-sans divide-y divide-gray-100">
                {blogs.length > 0 ? blogs.map((blog) => (
                  <tr key={blog.id} className="hover:bg-slate-50/80 transition-colors">
                    <td className="py-3 px-5">
                      {blog.thumbnail ? (
                        <img src={blog.thumbnail} alt={blog.title} className="w-16 h-12 object-cover rounded-lg" />
                      ) : (
                        <div className="w-16 h-12 bg-gray-100 rounded-lg flex items-center justify-center text-gray-400">
                          <FileText size={16} />
                        </div>
                      )}
                    </td>
                    <td className="py-3 px-5 font-medium text-gray-800 line-clamp-2">{blog.title}</td>
                    <td className="py-3 px-5 text-gray-600">{blog.user?.fullName || 'Admin'}</td>
                    <td className="py-3 px-5 text-gray-600">{new Date(blog.createdAt).toLocaleDateString('vi-VN')}</td>
                    <td className="py-3 px-5 text-center">
                      <div className="flex justify-center items-center gap-1">
                        <button
                          onClick={() => openDetail(blog)}
                          className="p-1.5 text-gray-400 hover:text-primary rounded-lg transition-colors"
                          title="Xem chi tiết"
                        >
                          <Eye size={16} />
                        </button>
                        <button
                          onClick={() => openForm(blog)}
                          className="p-1.5 text-blue-600 hover:bg-blue-50 rounded-lg transition-colors"
                          title="Chỉnh sửa"
                        >
                          <Edit size={16} />
                        </button>
                        <button
                          onClick={() => openDelete(blog)}
                          className="p-1.5 text-danger hover:bg-red-50 rounded-lg transition-colors"
                          title="Xóa"
                        >
                          <Trash2 size={16} />
                        </button>
                      </div>
                    </td>
                  </tr>
                )) : (
                  <tr>
                    <td colSpan="5" className="py-16 text-center">
                      <div className="flex flex-col items-center justify-center text-gray-400">
                        <FileText size={48} strokeWidth={1} className="mb-4 text-gray-300" />
                        <p className="text-base font-medium">Không tìm thấy bài viết nào</p>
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

      <BlogFormModal
        isOpen={isFormModalOpen}
        onClose={() => setIsFormModalOpen(false)}
        blog={selectedBlog}
        onSave={handleSaveBlog}
        isSubmitting={isSubmitting}
      />

      <BlogDetailModal
        isOpen={isDetailModalOpen}
        onClose={() => setIsDetailModalOpen(false)}
        blog={selectedBlog}
      />

      <Modal
        isOpen={isDeleteModalOpen}
        onClose={() => !isSubmitting && setIsDeleteModalOpen(false)}
        title="Xóa bài viết"
      >
        <div className="py-2">
          <p className="text-gray-700 font-sans text-base">
            Bạn có chắc muốn xóa bài viết <strong className="text-primary">{selectedBlog?.title}</strong>?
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
