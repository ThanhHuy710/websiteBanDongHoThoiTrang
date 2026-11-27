import api from "../configs/axios";

const UserService = {
  getAll: (page = 0, size = 10) => {
    let url = `/users?page=${page}&size=${size}`;
    return api.get(url);
  },
  advancedSearch: (keyword = "", isActives = [], roles = [], page = 0, size = 10) => {
    let url = `/users/search?page=${page}&size=${size}`;
    if (keyword) url += `&keyword=${encodeURIComponent(keyword)}`;
    if (isActives && isActives.length > 0) {
      isActives.forEach(isActive => {
        url += `&isActives=${isActive}`;
      });
    }
    if (roles && roles.length > 0) {
      roles.forEach(role => {
        url += `&roles=${encodeURIComponent(role)}`;
      });
    }
    return api.get(url);
  },
  getById: (id) => {
    return api.get(`/users/${id}`);
  },
  update: (id, formData) => {
    return api.put(`/users/${id}`, formData);
  },
  delete: (id) => {
    return api.delete(`/users/${id}`);
  },
  lockUser: (id) => {
    return api.put(`/users/${id}/lock`);
  },
  updateRole: (id, roleName) => {
    return api.put(`/users/${id}/role`, { roleName });
  }
};

export default UserService;
