import api from '../configs/axios';

const InventoryAlertService = {
  getLowStockAlerts: (page = 0, size = 8) =>
    api.get('/inventory/alerts/low-stock', { params: { page, size } }),
};

export default InventoryAlertService;
