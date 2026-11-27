import api from "../configs/axios";

const GlassMaterialService = {
  getAll: (page = 0, size = 10) => {
    return api.get(`/glass-materials?page=${page}&size=${size}`);
  },
  search: (name, page = 0, size = 10) => {
    return api.get(`/glass-materials/search?name=${name}&page=${page}&size=${size}`);
  },
  getById: (id) => {
    return api.get(`/glass-materials/${id}`);
  },
  create: (formData) => {
    return api.post("/glass-materials", formData);
  },
  update: (id, formData) => {
    return api.put(`/glass-materials/${id}`, formData);
  },
  delete: (id) => {
    return api.delete(`/glass-materials/${id}`);
  }
};

export default GlassMaterialService;
