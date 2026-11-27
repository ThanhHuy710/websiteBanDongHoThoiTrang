import api from "../configs/axios";

const StrapMaterialService = {
  getAll: (page = 0, size = 10, search = "") => {
    return api.get(`/strap-materials?page=${page}&size=${size}&name=${search}`);
  },
  getById: (id) => {
    return api.get(`/strap-materials/${id}`);
  },
  create: (formData) => {
    return api.post("/strap-materials", formData);
  },
  update: (id, formData) => {
    return api.put(`/strap-materials/${id}`, formData);
  },
  delete: (id) => {
    return api.delete(`/strap-materials/${id}`);
  }
};

export default StrapMaterialService;
