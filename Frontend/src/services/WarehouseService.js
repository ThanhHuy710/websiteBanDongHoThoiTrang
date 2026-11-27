import api from '../configs/axios';

const WarehouseService = {
  getAllWarehouses: async () => {
    return await api.get('/warehouses');
  },
  getWarehouseInventory: async (id, params) => {
    return await api.get(`/warehouses/${id}/inventory`, { params });
  }
};

export default WarehouseService;
