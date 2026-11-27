import { createContext, useCallback, useContext, useState, useEffect } from "react";
import { jwtDecode } from "jwt-decode";
import useCartStore from "../store/useCartStore";
import AuthService from "../services/AuthService";
import UserService from "../services/UserService";

//Note: Context này sẽ được dùng để quản lý trạng thái đăng nhập của người dùng,
//  bao gồm thông tin người dùng, vai trò (roles), và các hàm đăng nhập/đăng xuất.
//  Nó cũng sẽ đồng bộ giỏ hàng từ LocalStorage lên server khi người dùng đăng nhập.
const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);
  const [roles, setRoles] = useState([]);

  // Hàm tiện ích bóc tách Role từ Token của Keycloak
  const extractRolesFromToken = useCallback((token) => {
    if (!token) return [];
    try {
      const decoded = jwtDecode(token);
      return decoded?.realm_access?.roles || [];
    } catch (error) {
      console.error("Lỗi khi giải mã token:", error);
      return [];
    }
  }, []);

  const clearLocalSession = useCallback(() => {
    localStorage.removeItem("token");
    localStorage.removeItem("refreshToken");
    setUser(null);
    setRoles([]);
    useCartStore.getState().initGuestCart();
  }, []);

  const logout = useCallback(async () => {
    const refreshToken = localStorage.getItem("refreshToken");
    try {
      if (refreshToken) {
        await AuthService.logout({ refreshToken });
      }
    } catch (error) {
      console.error("Không thể kết thúc phiên đăng nhập tại Keycloak:", error);
    } finally {
      clearLocalSession();
    }
  }, [clearLocalSession]);

  const fetchUserProfile = useCallback(async (token) => {
    try {
      const decoded = jwtDecode(token);
      const userId = decoded.sub; // Keycloak lưu user ID ở trường sub
      const res = await UserService.getById(userId);
      setUser(res.data.result || res.data);
      setRoles(extractRolesFromToken(token));
    } catch (error) {
      console.error("Token hết hạn hoặc không lấy được profile:", error);
      clearLocalSession();
    }
  }, [clearLocalSession, extractRolesFromToken]);

  useEffect(() => {
    //khởi tạo auth
    const initAuth = async () => {
      const token = localStorage.getItem("token");
      if (token) {
        await fetchUserProfile(token);
        // Đã đăng nhập sẵn → load giỏ hàng từ server ngay
        try {
          const decoded = jwtDecode(token);
          const userId = decoded.sub;
          await useCartStore.getState().fetchCart(userId);
        } catch (e) {
          console.error("Lỗi khi load giỏ hàng ban đầu:", e);
        }
      } else {
        // Chưa đăng nhập: load giỏ hàng từ LocalStorage
        useCartStore.getState().initGuestCart();
      }
      setLoading(false);
    };

    initAuth();
  }, [fetchUserProfile]);

  /**
   * Gọi sau khi nhận được access_token.
   * Sẽ lấy profile rồi tự động đồng bộ giỏ hàng guest lên server.
   */
  const login = async (token, refreshToken) => {
    localStorage.setItem("token", token);
    if (refreshToken) {
      localStorage.setItem("refreshToken", refreshToken);
    }
    await fetchUserProfile(token);
    // Lấy userId từ token để sync cart
    try {
      const decoded = jwtDecode(token);
      const userId = decoded.sub;
      await useCartStore.getState().syncGuestCartToServer(userId);
    } catch (e) {
      console.error("Lỗi khi đồng bộ giỏ hàng sau đăng nhập:", e);
    }
  };

  const updateUser = (userData) => {
    setUser((prev) => ({ ...prev, ...userData }));
  };

  return (
    <AuthContext.Provider
      value={{
        user,
        loading,
        isAuthenticated: !!user,
        isAdmin: roles.some(r => r.toUpperCase() === 'ADMIN' || r.toUpperCase() === 'ROLE_ADMIN'),
        isStaff: roles.some(r => r.toUpperCase() === 'STAFF' || r.toUpperCase() === 'ROLE_STAFF'),
        login,
        logout,
        updateUser,
      }}
    >
      {!loading && children}
    </AuthContext.Provider>
  );
}

// Hook cung cấp trạng thái đăng nhập, vai trò và các thao tác xác thực dùng chung.
// eslint-disable-next-line react-refresh/only-export-components
export const useAuth = () => {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error("useAuth must be used within AuthProvider");
  }
  return context;
};
