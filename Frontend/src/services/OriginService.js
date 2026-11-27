import api from "../configs/axios";

const OriginService = {
  getAll: (page = 0, size = 10, search = "") => {
    return api.get(`/origins?page=${page}&size=${size}&name=${search}`);
  },
  getById: (id) => {
    return api.get(`/origins/${id}`);
  },
  create: (formData) => {
    return api.post("/origins", formData);
  },
  update: (id, formData) => {
    return api.put(`/origins/${id}`, formData);
  },
  delete: (id) => {
    return api.delete(`/origins/${id}`);
  }
};

export default OriginService;
