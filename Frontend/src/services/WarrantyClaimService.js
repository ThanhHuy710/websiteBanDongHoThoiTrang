import api from "../configs/axios";

const WarrantyClaimService = {
  getAll: (page = 0, size = 10) =>
    api.get("/warranty-claims", { params: { page, size } }),

  advancedSearch: ({ search = "", status, sortDir = "DESC", page = 0, size = 10 } = {}) =>
    api.get("/warranty-claims/search", {
      params: {
        search: search || undefined,
        status: status || undefined,
        sortDir,
        page,
        size,
      },
    }),

  getMine: (page = 0, size = 10) =>
    api.get("/warranty-claims/mine", { params: { page, size } }),

  getById: (id) =>
    api.get(`/warranty-claims/${id}`),

  create: (formData) =>
    api.post("/warranty-claims", formData),

  updateStatus: (id, formData) =>
    api.patch(`/warranty-claims/${id}/status`, formData),

  delete: (id) =>
    api.delete(`/warranty-claims/${id}`),
};

export default WarrantyClaimService;
