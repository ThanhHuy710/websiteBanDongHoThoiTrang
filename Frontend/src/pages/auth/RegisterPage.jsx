import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import toast from 'react-hot-toast';
import { Mail, Lock, User, Phone, Eye, EyeOff } from 'lucide-react';
import Input from '../../components/ui/Input';
import Button from '../../components/ui/Button';
import AuthService from '../../services/AuthService';

const RegisterPage = () => {
  const [showPassword, setShowPassword] = useState(false);
  const [showConfirmPassword, setShowConfirmPassword] = useState(false);
  const [isLoading, setIsLoading] = useState(false);
  const [formData, setFormData] = useState({
    fullName: '',
    username: '',
    email: '',
    phoneNumber: '',
    password: '',
    confirmPassword: '',
  });
  const [errors, setErrors] = useState({});
  const navigate = useNavigate();

  const handleChange = (event) => {
    const { name, value } = event.target;
    setFormData((current) => ({ ...current, [name]: value }));
    setErrors((current) => ({ ...current, [name]: undefined }));
  };

  // VALIDATE FORM: Kiểm tra thông tin đăng ký và mật khẩu xác nhận trước khi gửi API.
  const onSubmit = async (event) => {
    event.preventDefault();
    const validationErrors = {};
    if (!formData.fullName.trim())
      validationErrors.fullName = "Vui lòng nhập họ và tên";
    if (!formData.username.trim())
      validationErrors.username = "Vui lòng nhập tên tài khoản";
    if (!formData.email.trim()) {
      validationErrors.email = "Vui lòng nhập email";
    } else if (
      !/^[A-Z0-9._%+-]+@[A-Z0-9.-]+\.[A-Z]{2,}$/i.test(formData.email.trim())
    ) {
      validationErrors.email = "Email không hợp lệ";
    }
    if (!formData.phoneNumber.trim())
      validationErrors.phoneNumber = "Vui lòng nhập số điện thoại";
    if (!formData.password) {
      validationErrors.password = "Vui lòng nhập mật khẩu";
    } else if (formData.password.length < 6) {
      validationErrors.password = "Mật khẩu tối thiểu 6 ký tự";
    }
    if (!formData.confirmPassword) {
      validationErrors.confirmPassword = "Vui lòng xác nhận mật khẩu";
    } else if (formData.confirmPassword !== formData.password) {
      validationErrors.confirmPassword = "Mật khẩu không khớp";
    }
    if (Object.keys(validationErrors).length > 0) {
      setErrors(validationErrors);
      return;
    }

    setIsLoading(true);
    try {
      const payload = {
        username: formData.username.trim(),
        email: formData.email.trim().toLowerCase(),
        fullName: formData.fullName.trim(),
        phoneNumber: formData.phoneNumber.trim(),
        password: formData.password,
      };

      const res = await AuthService.register(payload);
      if (res.success) {
        toast.success(
          res.message ||
            "Đăng ký thành công, vui lòng kiểm tra email để xác thực tài khoản!",
          { duration: 5000 },
        );
        // Tự động chuyển về trang đăng nhập sau 2 giây
        setTimeout(() => {
          navigate("/login");
        }, 2000);
      } else {
        toast.error(res.message || "Đăng ký thất bại");
      }
    } catch (error) {
      toast.error(error.response?.data?.message || "Đã có lỗi xảy ra khi đăng ký");
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="min-h-screen grid md:grid-cols-2 bg-slate-50">
      {/* Cột trái (Image Side) */}
      <div className="relative hidden md:flex flex-col justify-center items-center">
        <div className="absolute inset-0">
          <img
            src="https://images.unsplash.com/photo-1522312346375-d1a52e2b99b3?q=80&w=1994&auto=format&fit=crop"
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
      <div className="flex items-center justify-center p-6 sm:p-12 overflow-y-auto">
        <div className="w-full max-w-md bg-white rounded-luxury shadow-card p-8 sm:p-10 my-auto">
          <h2 className=" text-3xl text-primary font-bold text-center mb-8">
            Tạo tài khoản
          </h2>

          <form className="space-y-5" onSubmit={onSubmit}>
            <Input
              label="Họ và tên"
              icon={User}
              placeholder="Nhập họ và tên"
              name="fullName"
              value={formData.fullName}
              onChange={handleChange}
              error={errors.fullName}
            />

            <Input
              label="Tên tài khoản"
              icon={User}
              placeholder="Nhập tên tài khoản"
              name="username"
              value={formData.username}
              onChange={handleChange}
              error={errors.username}
            />

            <Input
              label="Email"
              type="email"
              icon={Mail}
              placeholder="Nhập email"
              name="email"
              value={formData.email}
              onChange={handleChange}
              error={errors.email}
            />

            <Input
              label="Số điện thoại"
              type="tel"
              icon={Phone}
              placeholder="Nhập số điện thoại"
              name="phoneNumber"
              value={formData.phoneNumber}
              onChange={handleChange}
              error={errors.phoneNumber}
            />

            <Input
              label="Mật khẩu"
              type={showPassword ? 'text' : 'password'}
              icon={Lock}
              placeholder="Nhập mật khẩu"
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

            <Input
              label="Xác nhận mật khẩu"
              type={showConfirmPassword ? 'text' : 'password'}
              icon={Lock}
              placeholder="Nhập lại mật khẩu"
              name="confirmPassword"
              value={formData.confirmPassword}
              onChange={handleChange}
              error={errors.confirmPassword}
              rightElement={
                <button
                  type="button"
                  className="text-gray-400 hover:text-primary transition-colors focus:outline-none"
                  onClick={() => setShowConfirmPassword(!showConfirmPassword)}
                >
                  {showConfirmPassword ? <EyeOff size={20} /> : <Eye size={20} />}
                </button>
              }
            />

            <div className="pt-2">
              <Button
                type="submit"
                variant="primary"
                className="w-full"
                isLoading={isLoading}
              >
                Đăng ký
              </Button>
            </div>
          </form>

          <div className="mt-8 text-center text-sm font-sans text-gray-600">
            Đã có tài khoản?{' '}
            <Link to="/login" className="font-medium text-primary hover:text-gold transition-colors">
              Đăng nhập ngay
            </Link>
          </div>
        </div>
      </div>
    </div>
  );
};

export default RegisterPage;
