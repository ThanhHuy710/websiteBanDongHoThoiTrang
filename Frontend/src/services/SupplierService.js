import api from '../configs/axios';

const SupplierService = {
  getAllSuppliers: async (page = 0, size = 10) => {
    return await api.get(`/suppliers?page=${page}&size=${size}`);
  },

  searchSuppliers: async (keyword, page = 0, size = 10) => {
    return await api.get(`/suppliers/search?keyword=${encodeURIComponent(keyword)}&page=${page}&size=${size}`);
  },

  getSupplierById: async (id) => {
    return await api.get(`/suppliers/${id}`);
  },

  createSupplier: async (data) => {
    return await api.post('/suppliers', data);
  },

  updateSupplier: async (id, data) => {
    return await api.put(`/suppliers/${id}`, data);
  },

  deleteSupplier: async (id) => {
    return await api.delete(`/suppliers/${id}`);
  }
};

export default SupplierService;
