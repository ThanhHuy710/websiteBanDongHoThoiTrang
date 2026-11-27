import api from "../configs/axios";

const AuthService = {
  login: (data) => {
    return api.post(`/auth/login`, data);
  },
  register: (data) => {
    return api.post(`/auth/register`, data);
  },
  refresh: (data) => {
    return api.post(`/auth/refresh`, data);
  },
  logout: (data) => {
    return api.post(`/auth/logout`, data);
  },
  forgotPassword: (data) => {
    return api.post(`/auth/forgot-password`, data);
  },
  changePassword: (userId, data) => {
    return api.post(`/auth/change-password/${userId}`, data);
  },
  syncGoogle: () => {
    return api.post(`/auth/sync-google`);
  }
};

export default AuthService;
