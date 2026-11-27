import { useEffect } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import AuthService from '../../services/AuthService';
import IdentityProviderService from '../../services/IdentityProviderService';
import { useAuth } from '../../contexts/AuthContext';

const Callback = () => {
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();
  const { login } = useAuth();

  useEffect(() => {
    // 1. Trích xuất tham số 'code' từ URL do Keycloak/Google dội về
    const code = searchParams.get('code');

    if (code) {
      // 2. Gọi API ngầm (POST) sang Keycloak để đổi 'code' lấy chuỗi Access Token (JWT)
      const exchangeCodeForToken = async () => {
        try {
          const tokenData = await IdentityProviderService.exchangeAuthorizationCode(code);
          const accessToken = tokenData.access_token;
          const refreshToken = tokenData.refresh_token;
          
          // 3. Tạm thời lưu token vào localStorage để Axios Interceptor tự động đính kèm vào header
          localStorage.setItem('token', accessToken);
          if (refreshToken) localStorage.setItem('refreshToken', refreshToken);

          // 4. Gọi API đồng bộ thông tin User qua AuthService
          await AuthService.syncGoogle();

          // 5. Cập nhật state đăng nhập toàn cục (AuthContext)
          await login(accessToken, refreshToken);

          // 6. Mọi thứ thành công! Đá khách về trang chủ hoặc trang Checkout
          navigate('/checkout');
        } catch (error) {
          console.error("Lỗi xử lý đổi Token hoặc đồng bộ:", error);
          navigate('/login?error=failed');
        }
      };

      exchangeCodeForToken();
    }
  }, [searchParams, navigate, login]);

  return (
    <div style={{ textAlign: 'center', marginTop: '100px' }}>
      <h3>Đang xác thực tài khoản Google, vui lòng đợi trong giây lát...</h3>
    </div>
  );
};

export default Callback;
