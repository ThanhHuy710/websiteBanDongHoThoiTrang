import api from '../configs/axios';

const InventorySerialService = {
  getAll: ({ branchId = '', status = '', sortDir = 'DESC', page = 0, size = 10 } = {}) =>
    api.get('/inventory-serials', {
      params: {
        branchId: branchId || undefined,
        status: status || undefined,
        sortDir,
        page,
        size,
      },
    }),
};

export default InventorySerialService;
