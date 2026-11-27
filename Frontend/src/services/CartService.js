import api from "../configs/axios";

const CartService = {
  getCart: (userId) => {
    return api.get(`/carts/me`, { headers: { "X-User-Id": userId } });
  },
  addItem: (userId, data) => {
    return api.post(`/carts/items`, data, { headers: { "X-User-Id": userId } });
  },
  updateItem: (userId, detailId, data) => {
    return api.put(`/carts/items/${detailId}`, data, { headers: { "X-User-Id": userId } });
  },
  removeItem: (userId, detailId) => {
    return api.delete(`/carts/items/${detailId}`, { headers: { "X-User-Id": userId } });
  },
  syncCart: (userId, data) => {
    return api.post(`/carts/sync`, data, { headers: { "X-User-Id": userId } });
  }
};

export default CartService;
