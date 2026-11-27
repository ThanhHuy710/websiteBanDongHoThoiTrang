import axios from "axios"
import { jwtDecode } from "jwt-decode";
import AuthService from "../services/AuthService";

// Tạo phương thức
const api = axios.create({
  baseURL: "http://localhost:8080/api/v1",
  headers: {
    "Content-Type": "application/json",
  }
});

let isRefreshing = false;
let failedQueue: Array<{ resolve: (value?: unknown) => void; reject: (reason?: any) => void }> = [];

const processQueue = (error: any, token: string | null = null) => {
  failedQueue.forEach((prom) => {
    if (error) {
      prom.reject(error);
    } else {
      prom.resolve(token);
    }
  });
  failedQueue = [];
};

// INTERCEPTOR REQUEST: Trước khi gửi API đi, tự động đính kèm Token
api.interceptors.request.use(
  async (config) => {
    // Không kiểm tra token khi gọi các API auth (login, refresh, register)
    if (config.url?.includes('/auth/login')
      || config.url?.includes('/auth/refresh')
      || config.url?.includes('/auth/register')
      || config.url?.includes('/auth/logout')
      || config.url?.includes('/auth/forgot-password')) {
      return config;
    }

    let token = localStorage.getItem("token");
    if (token) {
      try {
        const decoded = jwtDecode<{ exp?: number }>(token);
        // Kiểm tra nếu token còn dưới 1 phút (60000ms) thì tự động gọi refresh token
        const isExpired = decoded.exp ? (decoded.exp * 1000 < Date.now() + 60000) : false;

        if (isExpired) {
          if (isRefreshing) {
            // Nếu đang refresh, cho request này vào hàng đợi
            return new Promise(function (resolve, reject) {
              failedQueue.push({ resolve, reject });
            })
              .then((newToken) => {
                config.headers.Authorization = `Bearer ${newToken}`;
                return config;
              })
              .catch((err) => {
                return Promise.reject(err);
              });
          }

          isRefreshing = true;

          try {
            const refreshToken = localStorage.getItem("refreshToken");
            if (!refreshToken) {
              throw new Error("Không tìm thấy refreshToken");
            }

            // Dùng AuthService.refresh
            const response = await AuthService.refresh({ refreshToken });

            const newAccessToken = response.data.access_token as string;
            const newRefreshToken = response.data.refresh_token as string;

            localStorage.setItem("token", newAccessToken);
            if (newRefreshToken) {
              localStorage.setItem("refreshToken", newRefreshToken);
            }
            token = newAccessToken;

            processQueue(null, token);
          } catch (err) {
            processQueue(err, null);
            localStorage.removeItem("token");
            localStorage.removeItem("refreshToken");
            window.location.href = "/login";
            return Promise.reject(err);
          } finally {
            isRefreshing = false;
          }
        }
      } catch (err) {
        // Lỗi giải mã JWT (token hỏng), xóa token
        localStorage.removeItem("token");
        localStorage.removeItem("refreshToken");
        token = null;
      }

      if (token) {
        config.headers.Authorization = `Bearer ${token}`;
      }
    }
    return config;
  },
  (error) => Promise.reject(error)
);

// INTERCEPTOR RESPONSE: Khi Backend trả dữ liệu về
api.interceptors.response.use(
  (response) => response.data, // Chỉ lấy phần data
  (error) => {
    // Nếu lỗi 401 (Hết hạn Token / Chưa đăng nhập) mà chưa bị bắt ở trên -> Xóa token cũ và đuổi ra trang Login
    if (error.response && error.response.status === 401) {
      localStorage.removeItem("token");
      localStorage.removeItem("refreshToken");
      window.location.href = "/login";
    }
    return Promise.reject(error);
  }
);

export default api;
