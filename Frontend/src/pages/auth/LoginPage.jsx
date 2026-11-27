import { useState } from 'react';
import { Link, useNavigate, useLocation } from 'react-router-dom';
import toast from 'react-hot-toast';
import { User, Lock, Eye, EyeOff } from 'lucide-react';
import Input from '../../components/ui/Input';
import Button from '../../components/ui/Button';
import { useAuth } from '../../contexts/AuthContext';
import AuthService from '../../services/AuthService';
import IdentityProviderService from '../../services/IdentityProviderService';
import { useSiteSettings } from '../../utils/siteSettings';

//page login
const LoginPage = () => {
  const { loginBackgroundUrl } = useSiteSettings();
  const [showPassword, setShowPassword] = useState(false);
  const [isLoading, setIsLoading] = useState(false);
  const [isForgotPassword, setIsForgotPassword] = useState(false);
  const [formData, setFormData] = useState({ username: '', password: '', email: '' });
  const [errors, setErrors] = useState({});
  const navigate = useNavigate();
  const location = useLocation();
  //khai báo cho use auth
  const { login } = useAuth();
  // Lấy redirect URL nếu có (vd: từ CartPage chuyển tới)
  const params = new URLSearchParams(location.search);
  const redirectTo = params.get('redirect') || '/';

  const handleChange = (event) => {
    const { name, value } = event.target;
    setFormData((current) => ({ ...current, [name]: value }));
    setErrors((current) => ({ ...current, [name]: undefined }));
  };

  // VALIDATE FORM: Kiểm tra tài khoản và mật khẩu trước khi đăng nhập.
  const onSubmit = async (event) => {
    event.preventDefault();
    const validationErrors = {};
    if (isForgotPassword) {
      if (!formData.email.trim())
        validationErrors.email = "Vui lòng nhập email";
    } else {
      if (!formData.username.trim())
        validationErrors.username = "Vui lòng nhập tài khoản";
      if (!formData.password)
        validationErrors.password = "Vui lòng nhập mật khẩu";
    }
    if (Object.keys(validationErrors).length > 0) {
      setErrors(validationErrors);
      return;
    }

    setIsLoading(true);
    try {
      if (isForgotPassword) {
        // Luồng quên mật khẩu
        const res = await AuthService.forgotPassword({ email: formData.email.trim() });
        if (res.success) {
          toast.success("Đã gửi mật khẩu mới đến gmail của người dùng, vui lòng kiểm tra...");
          setIsForgotPassword(false); // quay lại form đăng nhập
        } else {
          toast.error(res.message || "Không thể khôi phục mật khẩu");
        }
      } else {
        // Luồng đăng nhập
        const res = await AuthService.login({
          username: formData.username.trim(),
          password: formData.password,
        });
        if (res.success) {
          toast.success(res.message || "Đăng nhập thành công!");
          //cập nhật useAuth
          await login(res.data?.access_token, res.data?.refresh_token);
          navigate(redirectTo);
        } else {
          toast.error(res.message || "Đăng nhập thất bại");
        }
      }
    } catch (error) {
      toast.error(error.response?.data?.message || (isForgotPassword ? "Lỗi khôi phục mật khẩu" : "Tài khoản hoặc mật khẩu không chính xác"));
    } finally {
      setIsLoading(false);
    }
  };
  const handleGoogleLogin = () => {
    window.location.href = IdentityProviderService.getGoogleAuthorizationUrl();
  }
  return (
    <div className="min-h-screen grid md:grid-cols-2 bg-slate-50">
      {/* Cột trái (Image Side) */}
      <div className="relative hidden md:flex flex-col justify-center items-center">
        <div className="absolute inset-0">
          <img
            src={loginBackgroundUrl}
            alt="Luxury Watch"
            className="w-full h-full object-cover"
          />
          <div className="absolute inset-0 bg-black/60"></div>
        </div>
        <div className="relative z-10 text-center flex flex-col items-center">
          <h1 className=" text-gold text-5xl md:text-6xl font-bold tracking-widest mb-4">
            WATCH LUXURY
          </h1>
          <p className="font-sans text-white/90 text-lg md:text-xl tracking-wider uppercase">
            Thời gian là Vàng
          </p>
        </div>
      </div>

      {/* Cột phải (Form Side) */}
      <div className="flex items-center justify-center p-6 sm:p-12">
        <div className="w-full max-w-md bg-white rounded-luxury shadow-card p-8 sm:p-10">
          <h2 className=" text-3xl text-primary font-bold text-center mb-8">
            {isForgotPassword ? "Quên mật khẩu" : "Đăng nhập"}
          </h2>

          <form className="space-y-6" onSubmit={onSubmit}>
            {isForgotPassword ? (
              <Input
                label="Email"
                type="email"
                icon={User}
                placeholder="Nhập email của bạn"
                name="email"
                value={formData.email}
                onChange={handleChange}
                error={errors.email}
              />
            ) : (
              <>
                <Input
                  label="Tài khoản"
                  icon={User}
                  placeholder="Nhập username hoặc email của bạn"
                  autoComplete="username"
                  name="username"
                  value={formData.username}
                  onChange={handleChange}
                  error={errors.username}
                />

                <Input
                  label="Mật khẩu"
                  type={showPassword ? 'text' : 'password'}
                  icon={Lock}
                  placeholder="Nhập mật khẩu"
                  autoComplete="current-password"
                  name="password"
                  value={formData.password}
                  onChange={handleChange}
                  error={errors.password}
                  rightElement={
                    <button
                      type="button"
                      className="text-gray-400 hover:text-primary transition-colors focus:outline-none"
                      onClick={() => setShowPassword(!showPassword)}
                    >
                      {showPassword ? <EyeOff size={20} /> : <Eye size={20} />}
                    </button>
                  }
                />
              </>
            )}
            {!isForgotPassword && (
              <div className="flex items-center justify-between">
                <div className="flex items-center">
                  <input
                    id="remember-me"
                    type="checkbox"
                    className="h-4 w-4 text-primary focus:ring-primary border-gray-300 rounded cursor-pointer"
                  />
                  <label htmlFor="remember-me" className="ml-2 block text-sm font-sans text-gray-600 cursor-pointer">
                    Ghi nhớ đăng nhập
                  </label>
                </div>

                <div className="text-sm font-sans">
                  <button
                    type="button"
                    onClick={() => {
                      setIsForgotPassword(true);
                      setErrors({});
                    }}
                    className="font-medium text-primary hover:text-gold transition-colors"
                  >
                    Quên mật khẩu?
                  </button>
                </div>
              </div>
            )}

            <Button
              type="submit"
              variant="primary"
              className="w-full mt-2"
              isLoading={isLoading}
            >
              {isForgotPassword ? "Gửi mật khẩu mới" : "Đăng nhập"}
            </Button>

            {!isForgotPassword && (
              <>
                <div className="flex items-center my-4">
                  <div className="flex-grow border-t border-gray-300"></div>
                  <span className="mx-4 text-sm text-gray-500">Hoặc</span>
                  <div className="flex-grow border-t border-gray-300"></div>
                </div>

                <Button
                  type="button"
                  variant="outline"
                  className="w-full flex items-center justify-center gap-2"
                  onClick={() => handleGoogleLogin()}
                >
                  <svg className="h-5 w-5" viewBox="0 0 24 24" aria-hidden="true">
                    <path fill="#4285F4" d="M21.6 12.23c0-.71-.06-1.4-.18-2.05H12v3.88h5.38a4.6 4.6 0 0 1-2 3.02v2.52h3.24c1.9-1.75 2.98-4.32 2.98-7.37Z" />
                    <path fill="#34A853" d="M12 22c2.7 0 4.97-.9 6.62-2.4l-3.24-2.52c-.9.6-2.05.96-3.38.96-2.6 0-4.81-1.76-5.6-4.12H3.06v2.6A10 10 0 0 0 12 22Z" />
                    <path fill="#FBBC05" d="M6.4 13.92A6.02 6.02 0 0 1 6.08 12c0-.67.11-1.32.32-1.92v-2.6H3.06A10 10 0 0 0 2 12c0 1.61.39 3.14 1.06 4.52l3.34-2.6Z" />
                    <path fill="#EA4335" d="M12 5.96c1.47 0 2.79.5 3.83 1.5l2.87-2.88A9.62 9.62 0 0 0 12 2a10 10 0 0 0-8.94 5.48l3.34 2.6c.79-2.36 3-4.12 5.6-4.12Z" />
                  </svg>
                  Đăng nhập bằng Google
                </Button>
              </>
            )}

            {isForgotPassword && (
              <div className="text-center mt-4">
                <button
                  type="button"
                  onClick={() => {
                    setIsForgotPassword(false);
                    setErrors({});
                  }}
                  className="text-sm text-gray-500 hover:text-primary transition-colors"
                >
                  Quay lại đăng nhập
                </button>
              </div>
            )}
          </form>

          <div className="mt-8 text-center text-sm font-sans text-gray-600">
            Chưa có tài khoản?{' '}
            <Link to="/register" className="font-medium text-primary hover:text-gold transition-colors">
              Đăng ký ngay
            </Link>
          </div>
        </div>
      </div>
    </div>
  );
};

export default LoginPage;
