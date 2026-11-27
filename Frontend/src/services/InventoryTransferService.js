import api from "../configs/axios";

const InventoryTransferService = {
  checkStockBySku: (sku) => {
    return api.get(`/transfers/check-stock?sku=${sku}`);
  },

  getAvailableSerials: (sku, warehouseId) => {
    return api.get(`/transfers/serials?sku=${sku}&warehouseId=${warehouseId}`);
  },
  
  createTransfer: (data) => {
    return api.post("/transfers", data);
  },
  
  approveTransfer: (id) => {
    return api.put(`/transfers/${id}/approve`);
  },
  
  shipTransfer: (id) => {
    return api.put(`/transfers/${id}/ship`);
  },

  cancelTransfer: (id) => {
    return api.put(`/transfers/${id}/cancel`);
  },
  
  confirmTransfer: (id) => {
    return api.put(`/transfers/${id}/confirm`);
  },
  
  getTransfers: (page = 0, size = 10) => {
    return api.get(`/transfers?page=${page}&size=${size}`);
  },

  searchTransfers: (filters, page = 0, size = 10) => {
    return api.post(`/transfers/search?page=${page}&size=${size}`, filters);
  }
};

export default InventoryTransferService;
