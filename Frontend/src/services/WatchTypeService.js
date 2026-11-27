import api from "../configs/axios";

const WatchTypeService = {
  getAll: (page = 0, size = 10) => {
    return api.get(`/watch-types?page=${page}&size=${size}`);
  },
  search: (name, page = 0, size = 10) => {
    return api.get(`/watch-types/search?name=${name}&page=${page}&size=${size}`);
  },
  getById: (id) => {
    return api.get(`/watch-types/${id}`);
  },
  create: (formData) => {
    return api.post("/watch-types", formData);
  },
  update: (id, formData) => {
    return api.put(`/watch-types/${id}`, formData);
  },
  delete: (id) => {
    return api.delete(`/watch-types/${id}`);
  }
};

export default WatchTypeService;
