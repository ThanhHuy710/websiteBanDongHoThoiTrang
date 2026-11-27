import api from "../configs/axios";

const ProductService = {
  // Lấy danh sách có phân trang và lọc
  getAll: (page = 0, size = 10, search = "") => {
    return api.get(`/products?page=${page}&size=${size}&name=${search}`);
  },

  // Lấy chi tiết
  getById: (id) => {
    return api.get(`/products/${id}`);
  },

  getTopSellingMenWatches: (limit = 8) => {
    return api.get("/products/top-selling/men", { params: { limit } });
  },

  getTopSellingWomenWatches: (limit = 8) => {
    return api.get("/products/top-selling/women", { params: { limit } });
  },

  // Tìm kiếm nâng cao
  searchAdvanced: (params) => {
    return api.get(`/products/search`, { params });
  },

  // Thêm mới
  create: (formData) => {
    return api.post("/products", formData);
  },

  // Update
  update: (id, formData) => {
    return api.put(`/products/${id}`, formData);
  },

  // Xóa
  delete: (id) => {
    return api.delete(`/products/${id}`);
  }
};

export default ProductService;
