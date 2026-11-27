import api from "../configs/axios";

const CategoryService = {
  getAll: (page = 0, size = 100) =>
    api.get("/categories", { params: { page, size } }),

  getById: (id) =>
    api.get(`/categories/${id}`),

  create: (formData) =>
    api.post("/categories", formData),

  update: (id, formData) =>
    api.put(`/categories/${id}`, formData),

  delete: (id) =>
    api.delete(`/categories/${id}`),
};

export default CategoryService;
