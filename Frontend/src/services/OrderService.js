import api from "../configs/axios";

const OrderService = {
  getAll: (branchId = "", page = 0, size = 10) => {
    let url = `/orders?page=${page}&size=${size}`;
    if (branchId) url += `&branchId=${branchId}`;
    return api.get(url);
  },
  advancedSearch: (filters = {}) => {
    let url = `/orders/search?page=${filters.page || 0}&size=${filters.size || 10}`;
    if (filters.branchId) url += `&branchId=${filters.branchId}`;
    if (filters.keyword) url += `&customerName=${encodeURIComponent(filters.keyword)}`;
    if (filters.status) url += `&status=${filters.status}`;
    if (filters.sortDirection) url += `&sortDirection=${filters.sortDirection}`;
    return api.get(url);
  },
  getById: (id) => {
    return api.get(`/orders/${id}`);
  },
  getUserOrders: (userId, page = 0, size = 10) => {
    return api.get(`/orders/user/${userId}?page=${page}&size=${size}`);
  },
  create: (formData) => {
    return api.post("/orders", formData, { withCredentials: true });
  },
  update: (id, formData) => {
    return api.put(`/orders/${id}`, formData);
  },
  delete: (id) => {
    return api.delete(`/orders/${id}`);
  },
  cancel: (id) => {
    return api.put(`/orders/${id}/customer-status`, { status: "CANCELLED" });
  },
  confirmReceived: (id) => {
    return api.put(`/orders/${id}/customer-status`, { status: "RECEIVED" });
  },
  fulfill: (data) => {
    return api.post("/orders/fulfill", data);
  },
  getAvailableSerials: (branchId, variantId) => {
    return api.get(`/orders/available-serials?branchId=${branchId}&variantId=${variantId}`);
  },
  getReturnedOrders: (page = 0, size = 10) =>
    api.get("/orders/returns", { params: { page, size } }),
  getReturnedOrder: (orderId) =>
    api.get(`/orders/returns/${orderId}`),
  processReturnedOrder: (orderId, items) =>
    api.post(`/orders/returns/${orderId}/process`, { items }),
};

export default OrderService;
