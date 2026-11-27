import api from "../configs/axios";

const DialShapeService = {
  getAll: (page = 0, size = 10) => {
    return api.get(`/dial-shapes?page=${page}&size=${size}`);
  },
  search: (name, page = 0, size = 10) => {
    return api.get(`/dial-shapes/search?name=${name}&page=${page}&size=${size}`);
  },
  getById: (id) => {
    return api.get(`/dial-shapes/${id}`);
  },
  create: (formData) => {
    return api.post("/dial-shapes", formData);
  },
  update: (id, formData) => {
    return api.put(`/dial-shapes/${id}`, formData);
  },
  delete: (id) => {
    return api.delete(`/dial-shapes/${id}`);
  }
};

export default DialShapeService;
