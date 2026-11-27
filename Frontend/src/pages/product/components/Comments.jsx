import { useState, useEffect, useRef, useCallback } from 'react';
import toast from 'react-hot-toast';
import { useAuth } from '../../../contexts/AuthContext';
import ReviewService from '../../../services/ReviewService';
import Pagination from '../../../components/ui/Pagination';
import LoadingSpinner from '../../../components/ui/LoadingSpinner';
import Button from '../../../components/ui/Button';
import { Star, MessageSquare, Pencil, Trash2, X } from 'lucide-react';
import Modal from '../../../components/ui/Modal';

const Comments = ({ productId, variants }) => {
  const { user } = useAuth();
  const [reviews, setReviews] = useState([]);
  const [loading, setLoading] = useState(false);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [rating, setRating] = useState(5);
  const [formData, setFormData] = useState({ variantId: '', commentContent: '' });
  const [errors, setErrors] = useState({});

  const [editingReviewId, setEditingReviewId] = useState(null);
  const [isDeleteModalOpen, setIsDeleteModalOpen] = useState(false);
  const [reviewToDelete, setReviewToDelete] = useState(null);

  const formRef = useRef(null);

  const fetchReviews = useCallback(async (currentPage) => {
    try {
      setLoading(true);
      const res = await ReviewService.getReviewsByProductId(productId, currentPage, 5);
      const json = res.data?.success !== undefined ? res.data : res;
      if (json && json.success) {
        const pageData = json.data;
        setReviews(Array.isArray(pageData) ? pageData : (pageData?.data || []));
        setTotalPages(pageData?.totalPages || 0);
        setTotalElements(pageData?.totalElements || 0);
      }
    } catch (error) {
      console.error("Lỗi tải bình luận:", error);
    } finally {
      setLoading(false);
    }
  }, [productId]);

  useEffect(() => {
    if (productId) {
      // eslint-disable-next-line react-hooks/set-state-in-effect
      fetchReviews(page);
    }
  }, [productId, page, fetchReviews]);

  const handleChange = (event) => {
    const { name, value } = event.target;
    setFormData((current) => ({ ...current, [name]: value }));
    setErrors((current) => ({ ...current, [name]: undefined }));
  };

  // VALIDATE FORM: Kiểm tra phiên bản và nội dung trước khi gửi đánh giá.
  const onSubmit = async (event) => {
    event.preventDefault();
    if (!user) {
      toast.error('Vui lòng đăng nhập để đánh giá');
      return;
    }
    const validationErrors = {};
    if (!formData.variantId) validationErrors.variantId = 'Vui lòng chọn phiên bản';
    if (!formData.commentContent.trim()) {
      validationErrors.commentContent = 'Vui lòng nhập nội dung đánh giá';
    }
    if (Object.keys(validationErrors).length > 0) {
      setErrors(validationErrors);
      return;
    }
    try {
      setIsSubmitting(true);
      const payload = {
        variantId: formData.variantId,
        ratingStars: rating,
        commentContent: formData.commentContent.trim()
      };

      let res;
      if (editingReviewId) {
        res = await ReviewService.updateReview(user.id, editingReviewId, payload);
      } else {
        res = await ReviewService.createReview(user.id, payload);
      }

      const isSuccess = res?.success !== undefined ? res.success : res?.data?.success;
      if (isSuccess) {
        toast.success(editingReviewId ? 'Cập nhật đánh giá thành công' : 'Gửi đánh giá thành công');
        cancelEdit();
        if (!editingReviewId) {
          setPage(0); // Về trang đầu tiên
          fetchReviews(0);
        } else {
          fetchReviews(page);
        }
      }
    } catch (error) {
      toast.error(error.response?.data?.message || 'Có lỗi xảy ra');
    } finally {
      setIsSubmitting(false);
    }
  };

  const handleEditClick = (review) => {
    setEditingReviewId(review.id);
    setFormData({
      variantId: review.variant?.id || '',
      commentContent: review.commentContent || ''
    });
    setErrors({});
    setRating(review.ratingStars);
    if (formRef.current) {
      formRef.current.scrollIntoView({ behavior: 'smooth', block: 'center' });
    }
  };

  const cancelEdit = () => {
    setEditingReviewId(null);
    setFormData({ variantId: '', commentContent: '' });
    setErrors({});
    setRating(5);
  };

  const handleDeleteClick = (review) => {
    setReviewToDelete(review);
    setIsDeleteModalOpen(true);
  };

  const confirmDelete = async () => {
    try {
      setIsSubmitting(true);
      const res = await ReviewService.deleteReview(user.id, reviewToDelete.id);
      const isSuccess = res?.success !== undefined ? res.success : res?.data?.success;
      if (isSuccess) {
        toast.success('Xóa đánh giá thành công');
        setIsDeleteModalOpen(false);
        setReviewToDelete(null);
        if (editingReviewId === reviewToDelete.id) {
          cancelEdit();
        }
        fetchReviews(page);
      }
    } catch (error) {
      toast.error(error.response?.data?.message || 'Lỗi khi xóa đánh giá');
    } finally {
      setIsSubmitting(false);
    }
  };


  const renderStars = (count) => {
    return (
      <div className="flex">
        {[...Array(5)].map((_, i) => (
          <Star
            key={i}
            className={`w-4 h-4 ${i < count ? 'text-yellow-400 fill-yellow-400' : 'text-gray-300'}`}
          />
        ))}
      </div>
    );
  };

  return (
    <div className="bg-white rounded-luxury shadow-card p-8">
      <div className="flex items-center justify-between mb-6 border-b border-gray-100 pb-4">
        <h2 className="text-xl  font-bold text-primary flex items-center gap-2">
          <MessageSquare className="w-5 h-5 text-gold" />
          Đánh giá sản phẩm ({totalElements})
        </h2>
      </div>

      {/* Form Đánh giá */}
      {user ? (
        <form ref={formRef} onSubmit={onSubmit} className="mb-8 bg-slate-50 p-6 rounded-xl border border-gray-100 relative">
          {editingReviewId && (
            <button
              type="button"
              onClick={cancelEdit}
              className="absolute top-4 right-4 text-gray-400 hover:text-gray-600 p-1"
              title="Hủy sửa"
            >
              <X className="w-5 h-5" />
            </button>
          )}

          <h3 className="font-semibold text-gray-800 mb-4 font-sans">
            {editingReviewId ? 'Chỉnh sửa đánh giá của bạn' : 'Viết đánh giá của bạn'}
          </h3>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-4 mb-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Phiên bản bạn đã mua</label>
              <select
                name="variantId"
                value={formData.variantId}
                onChange={handleChange}
                className="w-full p-2.5 bg-white border border-gray-300 rounded-lg focus:ring-primary focus:border-primary font-sans text-sm"
              >
                <option value="">-- Chọn phiên bản --</option>
                {variants?.map(v => (
                  <option key={v.id} value={v.id}>{v.colorScheme} - {v.strapMaterial?.name}</option>
                ))}
              </select>
              {errors.variantId && <span className="text-xs text-danger mt-1">{errors.variantId}</span>}
            </div>

            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Chất lượng sản phẩm</label>
              <div className="flex items-center h-10 gap-1">
                {[1, 2, 3, 4, 5].map((star) => (
                  <button
                    type="button"
                    key={star}
                    onClick={() => setRating(star)}
                    className="focus:outline-none transition-transform hover:scale-110"
                  >
                    <Star
                      className={`w-6 h-6 ${star <= rating ? 'text-yellow-400 fill-yellow-400' : 'text-gray-300'}`}
                    />
                  </button>
                ))}
                <span className="ml-2 text-sm text-gray-500 font-medium">({rating} sao)</span>
              </div>
            </div>
          </div>

          <div className="mb-4">
            <label className="block text-sm font-medium text-gray-700 mb-1">Nội dung đánh giá</label>
            <textarea
              name="commentContent"
              value={formData.commentContent}
              onChange={handleChange}
              rows="4"
              placeholder="Sản phẩm này tuyệt vời..."
              className="w-full p-3 bg-white border border-gray-300 rounded-lg focus:ring-primary focus:border-primary font-sans text-sm resize-none"
            ></textarea>
            {errors.commentContent && <span className="text-xs text-danger mt-1">{errors.commentContent}</span>}
          </div>

          <div className="flex justify-end gap-3">
            {editingReviewId && (
              <Button type="button" variant="outline" onClick={cancelEdit} disabled={isSubmitting}>
                Hủy
              </Button>
            )}
            <Button type="submit" variant="primary" isLoading={isSubmitting}>
              {editingReviewId ? 'Cập nhật' : 'Gửi đánh giá'}
            </Button>
          </div>
        </form>
      ) : (
        <div className="mb-8 p-6 bg-blue-50 text-blue-800 rounded-xl border border-blue-100 flex justify-between items-center">
          <p className="font-sans text-sm">Vui lòng đăng nhập để gửi đánh giá của bạn về sản phẩm này.</p>
        </div>
      )}

      {/* Danh sách đánh giá */}
      <div className="space-y-6">
        {loading ? (
          <div className="py-10 flex justify-center"><LoadingSpinner text="Đang tải đánh giá..." /></div>
        ) : reviews.length > 0 ? (
          <>
            {reviews.map((review) => (
              <article key={review.id} className={`p-5 bg-white border ${editingReviewId === review.id ? 'border-primary ring-1 ring-primary/20' : 'border-gray-100'} rounded-xl hover:shadow-sm transition-shadow`}>
                <div className="flex items-start justify-between mb-2">
                  <div className="flex items-center gap-3">
                    {review.user?.avatarUrl ? (
                      <img src={review.user.avatarUrl} alt="Avatar" className="w-10 h-10 rounded-full object-cover border border-gray-200" />
                    ) : (
                      <div className="w-10 h-10 bg-primary/10 rounded-full flex items-center justify-center text-primary font-bold">
                        {(review.user?.fullName || review.user?.username || 'U')[0].toUpperCase()}
                      </div>
                    )}
                    <div>
                      <p className="text-sm font-bold text-gray-900 font-sans">
                        {review.user?.fullName || review.user?.username}
                      </p>
                      <div className="flex items-center gap-2 mt-0.5">
                        {renderStars(review.ratingStars)}
                        <span className="text-xs text-gray-500 italic">
                          Phiên bản: {review.variant?.colorScheme}
                        </span>
                      </div>
                    </div>
                  </div>
                  <div className="flex items-center gap-3">
                    <time className="text-xs text-gray-500 font-medium bg-gray-50 px-2 py-1 rounded">
                      {new Date(review.createdAt).toLocaleDateString('vi-VN')}
                    </time>
                    {user && user.id === review.user?.id && (
                      <div className="flex items-center gap-1 bg-gray-50 rounded-lg p-0.5 border border-gray-100">
                        <button
                          onClick={() => handleEditClick(review)}
                          className="p-1.5 text-gray-500 hover:text-primary hover:bg-white rounded-md transition-all"
                          title="Sửa đánh giá"
                        >
                          <Pencil className="w-3.5 h-3.5" />
                        </button>
                        <button
                          onClick={() => handleDeleteClick(review)}
                          className="p-1.5 text-gray-500 hover:text-danger hover:bg-white rounded-md transition-all"
                          title="Xóa đánh giá"
                        >
                          <Trash2 className="w-3.5 h-3.5" />
                        </button>
                      </div>
                    )}
                  </div>
                </div>
                <p className="text-gray-600 font-sans text-sm mt-3 pl-13 leading-relaxed">
                  {review.commentContent}
                </p>
              </article>
            ))}

            {totalPages > 1 && (
              <div className="mt-8">
                <Pagination
                  currentPage={page}
                  totalPages={totalPages}
                  totalElements={totalElements}
                  limit={5}
                  onChangePage={setPage}
                />
              </div>
            )}
          </>
        ) : (
          <div className="text-center py-10 bg-slate-50 rounded-xl border border-dashed border-gray-200">
            <MessageSquare className="w-10 h-10 text-gray-300 mx-auto mb-3" />
            <p className="text-gray-500 font-sans text-sm">Chưa có đánh giá nào cho sản phẩm này.</p>
            <p className="text-gray-400 font-sans text-xs mt-1">Hãy là người đầu tiên đánh giá sản phẩm!</p>
          </div>
        )}
      </div>

      <Modal
        isOpen={isDeleteModalOpen}
        onClose={() => !isSubmitting && setIsDeleteModalOpen(false)}
        title="Xóa đánh giá"
      >
        <div className="py-2">
          <p className="text-gray-700 font-sans text-base">
            Bạn có chắc chắn muốn xóa đánh giá này không? Hành động này không thể hoàn tác.
          </p>
        </div>
        <div className="flex justify-end gap-3 mt-6">
          <Button variant="outline" onClick={() => setIsDeleteModalOpen(false)} disabled={isSubmitting}>Hủy bỏ</Button>
          <Button variant="danger" onClick={confirmDelete} isLoading={isSubmitting}>Xóa</Button>
        </div>
      </Modal>
    </div>
  );
};

export default Comments;
