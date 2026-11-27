import api from "../configs/axios";

const MovementTypeService = {
  getAll: (page = 0, size = 10) => {
    return api.get(`/movement-types?page=${page}&size=${size}`);
  },
  search: (name, page = 0, size = 10) => {
    return api.get(`/movement-types/search?name=${name}&page=${page}&size=${size}`);
  },
  getById: (id) => {
    return api.get(`/movement-types/${id}`);
  },
  create: (formData) => {
    return api.post("/movement-types", formData);
  },
  update: (id, formData) => {
    return api.put(`/movement-types/${id}`, formData);
  },
  delete: (id) => {
    return api.delete(`/movement-types/${id}`);
  }
};

export default MovementTypeService;
