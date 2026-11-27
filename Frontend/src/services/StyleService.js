import api from "../configs/axios";

const StyleService = {
  getAll: (page = 0, size = 10) => {
    return api.get(`/styles?page=${page}&size=${size}`);
  },
  search: (name, page = 0, size = 10) => {
    return api.get(`/styles/search?name=${name}&page=${page}&size=${size}`);
  },
  getById: (id) => {
    return api.get(`/styles/${id}`);
  },
  create: (formData) => {
    return api.post("/styles", formData);
  },
  update: (id, formData) => {
    return api.put(`/styles/${id}`, formData);
  },
  delete: (id) => {
    return api.delete(`/styles/${id}`);
  }
};

export default StyleService;
