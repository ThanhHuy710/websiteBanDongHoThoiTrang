import api from "../configs/axios";

const DiscountService = {
  getDiscounts: (page = 0, size = 10) => {
    return api.get(`/discounts?page=${page}&size=${size}`);
  },
  advancedSearch: (filters = {}) => {
    let url = `/discounts/search?page=${filters.page || 0}&size=${filters.size || 10}`;
    if (filters.keyword) url += `&keyword=${encodeURIComponent(filters.keyword)}`;
    if (filters.typeId) url += `&typeId=${encodeURIComponent(filters.typeId)}`;
    if (filters.status) url += `&status=${encodeURIComponent(filters.status)}`;
    if (filters.sortBy) url += `&sortBy=${encodeURIComponent(filters.sortBy)}`;
    if (filters.sortDirection) url += `&sortDirection=${encodeURIComponent(filters.sortDirection)}`;
    return api.get(url);
  },
  createDiscount: (data) => {
    return api.post("/discounts", data);
  },
  updateDiscount: (id, data) => {
    return api.put(`/discounts/${id}`, data);
  },
  deleteDiscount: (id) => {
    return api.delete(`/discounts/${id}`);
  },
  checkDiscountCode: (code) => {
    return api.get(`/discounts/check/${code}`);
  },
  getDiscountTypes: () => {
    return api.get("/discount-types");
  }
};

export default DiscountService;
