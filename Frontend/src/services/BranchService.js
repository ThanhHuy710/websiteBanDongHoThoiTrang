import api from "../configs/axios";

const BranchService = {
  getAll: (page = 0, size = 100) => {
    return api.get(`/branches?page=${page}&size=${size}`);
  },
  getById: (id) => {
    return api.get(`/branches/${id}`);
  },
  getNearest: (data) => {
    return api.post('/branches/nearest', data);
  }
};

export default BranchService;
