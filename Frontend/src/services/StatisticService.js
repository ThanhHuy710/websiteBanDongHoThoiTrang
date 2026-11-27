import api from "../configs/axios";

const StatisticService = {
  getDashboardMetrics: (startDate, endDate, branchId) => {
    let url = `/statistics/dashboard?`;
    if (startDate) url += `startDate=${startDate}&`;
    if (endDate) url += `endDate=${endDate}&`;
    if (branchId) url += `branchId=${branchId}`;
    return api.get(url);
  },

  getProfitLoss: (year, branchId) =>
    api.get('/statistics/profit-loss', {
      params: {
        year: year || undefined,
        branchId: branchId || undefined,
      },
    }),

  getProductPerformance: (startDate, endDate, branchId) =>
    api.get('/statistics/product-performance', {
      params: {
        startDate: startDate || undefined,
        endDate: endDate || undefined,
        branchId: branchId || undefined,
      },
    }),
};

export default StatisticService;
