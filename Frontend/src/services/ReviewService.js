import api from '../configs/axios';

const ReviewService = {
  createReview: (userId, data) => {
    return api.post('/reviews', data, { headers: { "X-User-Id": userId } });
  },

  updateReview: (userId, id, data) => {
    return api.put(`/reviews/${id}`, data, { headers: { "X-User-Id": userId } });
  },

  getReviewsByProductId: (productId, page = 0, size = 10) => {
    return api.get(`/reviews/product/${productId}`, {
      params: { page, size }
    });
  },

  getAllReviewsAdmin: (page = 0, size = 10) => {
    return api.get('/reviews/admin', {
      params: { page, size }
    });
  },

  advancedSearch: (filters = {}) => {
    let url = `/reviews/search?page=${filters.page || 0}&size=${filters.size || 10}`;
    if (filters.keyword) url += `&keyword=${encodeURIComponent(filters.keyword)}`;
    if (filters.rating) url += `&rating=${filters.rating}`;
    if (filters.sortDirection) url += `&sortDirection=${filters.sortDirection}`;
    return api.get(url);
  },

  deleteReview: (userId, id) => {
    return api.delete(`/reviews/${id}`, { headers: { "X-User-Id": userId } });
  }
};

export default ReviewService;
