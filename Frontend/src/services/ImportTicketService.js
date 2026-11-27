import api from "../configs/axios";

const ImportTicketService = {
  getAll: (page = 0, size = 10) => {
    return api.get(`/import-tickets?page=${page}&size=${size}`);
  },
  getById: (id) => {
    return api.get(`/import-tickets/${id}`);
  },
  create: (data) => {
    return api.post(`/import-tickets`, data);
  },
  previewExcel: (formData) => {
    return api.post(`/import-tickets/preview-excel`, formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    });
  }
};

export default ImportTicketService;
