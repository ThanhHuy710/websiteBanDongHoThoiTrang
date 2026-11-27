import api from "../configs/axios";

const BrandService = {
  getAll: (page = 0, size = 10) => {
    return api.get(`/brands?page=${page}&size=${size}`);
  },
  search: (name, page = 0, size = 10) => {
    return api.get(`/brands/search?name=${name}&page=${page}&size=${size}`);
  },
  getById: (id) => {
    return api.get(`/brands/${id}`);
  },
  create: (formData) => {
    return api.post("/brands", formData);
  },
  update: (id, formData) => {
    return api.put(`/brands/${id}`, formData);
  },
  delete: (id) => {
    return api.delete(`/brands/${id}`);
  }
};

export default BrandService;
