import { Search, MessageSquare, Trash2, Star } from 'lucide-react';
import LoadingSpinner from '../../../components/ui/LoadingSpinner';
import Button from '../../../components/ui/Button';
import Modal from '../../../components/ui/Modal';
import Pagination from '../../../components/ui/Pagination';
import ReviewFilterSidebar from './components/ReviewFilterSidebar';
import { SlidersHorizontal } from 'lucide-react';
import useReviewManagement from './hooks/useReviewManagement';

// Page ghép giao diện danh sách và thao tác quản lý đánh giá.
export default function ReviewList() {
  // Lấy dữ liệu và handler từ hook quản lý đánh giá.
  const {
    reviews, loading, page, setPage, limit, setLimit, totalPages, totalElements,
    filters, isFilterOpen, setIsFilterOpen, isDeleteModalOpen, setIsDeleteModalOpen,
    selectedReview, isSubmitting, handleSearch, handleFilterChange, clearFilters, openDelete, handleDelete,
  } = useReviewManagement();

  const renderStars = (count) => {
    return (
      <div className="flex">
        {[...Array(5)].map((_, i) => (
          <Star
            key={i}
            className={`w-3.5 h-3.5 ${i < count ? 'text-yellow-400 fill-yellow-400' : 'text-gray-300'}`}
          />
        ))}
      </div>
    );
  };

  return (
    <div className="flex flex-col h-[calc(100vh-2rem)] space-y-4 relative overflow-hidden text-sm">
      {/* Phần tiêu đề, tìm kiếm và bộ lọc đánh giá */}
      <div className="shrink-0 bg-white rounded-xl shadow-sm p-4 border border-gray-100">
        <div className="flex flex-col md:flex-row items-center justify-between gap-4">
          <div className="flex items-center gap-3 w-full md:w-1/3">
            <div className="w-10 h-10 bg-blue-50 text-primary rounded-xl flex items-center justify-center">
              <MessageSquare size={20} strokeWidth={2.5} />
            </div>
            <div>
              <h2 className="text-xl  font-bold text-primary">Quản lý Đánh giá</h2>
              <p className="text-sm text-gray-500 font-sans">Quản lý bình luận, đánh giá của khách hàng</p>
            </div>
          </div>
          <div className="flex justify-center w-full md:w-1/3">
            <form onSubmit={handleSearch} className="relative w-full max-w-md">
              <Search className="absolute left-4 top-1/2 -translate-y-1/2 text-slate-400" size={18} />
              <input
                type="text"
                placeholder="Tìm kiếm nội dung/email..."
                value={filters.keyword}
                onChange={(e) => handleFilterChange('keyword', e.target.value)}
                className="w-full pl-11 pr-4 py-2.5 border-2 border-slate-300 bg-slate-50 rounded-full focus:outline-none focus:ring-4 focus:ring-primary/10 focus:border-primary focus:bg-white transition-all text-sm font-medium text-slate-700"
              />
            </form>
          </div>
          <div className="flex justify-end w-full md:w-1/3">
            <Button
              variant="outline"
              className="shrink-0 text-slate-700 border-slate-200 hover:bg-slate-50 rounded-lg"
              onClick={() => setIsFilterOpen(true)}
            >
              <SlidersHorizontal className="w-4 h-4 mr-2 text-primary" /> Bộ lọc Nâng Cao
            </Button>
          </div>
        </div>
      </div>

      {/* Phần bảng đánh giá và phân trang */}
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
                  <th className="py-4 px-5 font-semibold">Khách hàng</th>
                  <th className="py-4 px-5 font-semibold">Sản phẩm</th>
                  <th className="py-4 px-5 font-semibold">Đánh giá</th>
                  <th className="py-4 px-5 font-semibold">Nội dung</th>
                  <th className="py-4 px-5 font-semibold">Ngày đăng</th>
                  <th className="py-4 px-5 font-semibold text-center w-24">Thao tác</th>
                </tr>
              </thead>
              <tbody className="text-sm font-sans divide-y divide-gray-100">
                {reviews.length > 0 ? reviews.map((review) => (
                  <tr key={review.id} className="hover:bg-slate-50/80 transition-colors">
                    <td className="py-3 px-5">
                      <div className="font-medium text-gray-800">{review.user?.fullName || review.user?.username}</div>
                    </td>
                    <td className="py-3 px-5">
                      <div className="font-medium text-primary line-clamp-1">{review.variant?.product?.name}</div>
                      <div className="text-xs text-gray-500 mt-1">{review.variant?.colorScheme}</div>
                    </td>
                    <td className="py-3 px-5">
                      {renderStars(review.ratingStars)}
                    </td>
                    <td className="py-3 px-5 text-gray-600">
                      <div className="line-clamp-2" title={review.commentContent}>{review.commentContent}</div>
                    </td>
                    <td className="py-3 px-5 text-gray-500">
                      {new Date(review.createdAt).toLocaleDateString('vi-VN')}
                    </td>
                    <td className="py-3 px-5 text-center">
                      <button
                        onClick={() => openDelete(review)}
                        className="p-1.5 text-danger hover:bg-red-50 rounded-lg transition-colors"
                        title="Xóa đánh giá"
                      >
                        <Trash2 size={16} />
                      </button>
                    </td>
                  </tr>
                )) : (
                  <tr>
                    <td colSpan="6" className="py-16 text-center">
                      <div className="flex flex-col items-center justify-center text-gray-400">
                        <MessageSquare size={48} strokeWidth={1} className="mb-4 text-gray-300" />
                        <p className="text-base font-medium">Không tìm thấy đánh giá nào</p>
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

      <ReviewFilterSidebar
        filters={filters}
        handleFilterChange={handleFilterChange}
        isOpen={isFilterOpen}
        onClose={() => setIsFilterOpen(false)}
        clearFilters={clearFilters}
      />

      <Modal
        isOpen={isDeleteModalOpen}
        onClose={() => !isSubmitting && setIsDeleteModalOpen(false)}
        title="Xóa đánh giá"
      >
        <div className="py-2">
          <p className="text-gray-700 font-sans text-base">
            Bạn có chắc muốn xóa đánh giá của khách hàng <strong className="text-primary">{selectedReview?.fullName || selectedReview?.username}</strong>?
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
