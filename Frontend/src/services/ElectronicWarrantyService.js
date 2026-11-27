import api from "../configs/axios";

const ElectronicWarrantyService = {
  getAll: (page = 0, size = 10, search = "") => {
    return api.get(`/electronic-warranties?page=${page}&size=${size}&search=${search}`);
  },
  getById: (id) => {
    return api.get(`/electronic-warranties/${id}`);
  },
  getByUserId: (userId, page = 0, size = 10, search = "") => {
    return api.get(`/electronic-warranties/user/${userId}?page=${page}&size=${size}&search=${search}`);
  },
  create: (formData) => {
    return api.post("/electronic-warranties", formData);
  },
  update: (id, formData) => {
    return api.put(`/electronic-warranties/${id}`, formData);
  },
  delete: (id) => {
    return api.delete(`/electronic-warranties/${id}`);
  }
};

export default ElectronicWarrantyService;
