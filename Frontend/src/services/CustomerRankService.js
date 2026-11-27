import api from "../configs/axios";

const CustomerRankService = {
  getAll: (page = 0, size = 20) =>
    api.get("/customer-ranks", { params: { page, size } }),

  getById: (id) =>
    api.get(`/customer-ranks/${id}`),

  create: (formData) =>
    api.post("/customer-ranks", formData),

  update: (id, formData) =>
    api.put(`/customer-ranks/${id}`, formData),

  delete: (id) =>
    api.delete(`/customer-ranks/${id}`),
};

export default CustomerRankService;
