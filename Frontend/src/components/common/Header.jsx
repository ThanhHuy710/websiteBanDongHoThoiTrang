import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Search, User, ShoppingCart, LogOut, Shield, LayoutDashboard } from 'lucide-react';
import { useAuth } from '../../contexts/AuthContext';
import useCartStore from '../../store/useCartStore';
import { useSiteSettings } from '../../utils/siteSettings';

export default function Header() {
  const { isAuthenticated, user, logout, isAdmin, isStaff } = useAuth();
  const { totalQuantity, fetchCart } = useCartStore();
  const navigate = useNavigate();
  const [searchInput, setSearchInput] = useState('');
  const { logoUrl } = useSiteSettings();

  useEffect(() => {
    if (user && user.id) {
      fetchCart(user.id);
    }
  }, [user, fetchCart]);

  const handleSearch = (e) => {
    e.preventDefault();
    if (searchInput.trim()) {
      navigate(`/products?keyword=${encodeURIComponent(searchInput.trim())}`);
      setSearchInput('');
    }
  };

  return (
    <header className="w-full relative z-50">
      {/* Main Header */}
      <div className="bg-[#e9f0f4] py-4 border-b border-[#cbd7df] shadow-sm">
        <div className="container mx-auto flex items-center justify-between gap-3 px-4 min-[1100px]:grid min-[1100px]:grid-cols-[minmax(0,1fr)_minmax(280px,36rem)_minmax(0,1fr)] min-[1100px]:gap-4">
          {/* Logo */}
          <Link to="/" className="flex min-w-0 items-center justify-start">
            {logoUrl ? (
              <img src={logoUrl} alt="WATCH STORE" className="h-9 max-w-[115px] object-contain object-left min-[400px]:max-w-[145px] sm:h-11 sm:max-w-[180px] min-[1100px]:h-12 min-[1100px]:max-w-[210px]" />
            ) : (
              <h1 className="whitespace-nowrap text-lg font-bold tracking-wider text-gold min-[400px]:text-xl sm:text-2xl min-[1100px]:text-3xl">WATCH STORE</h1>
            )}
          </Link>

          {/* Search Bar */}
          <div className="hidden w-full min-[1100px]:block">
            <form onSubmit={handleSearch} className="relative w-full group">
              <input
                type="text"
                placeholder="Tìm kiếm sản phẩm..."
                className="w-full pl-4 pr-12 py-2.5 rounded-full border border-slate-300 focus:outline-none focus:border-gold focus:ring-1 focus:ring-gold bg-white focus:bg-white transition-all text-sm text-gray-700 placeholder-gray-400 shadow-sm"
                value={searchInput}
                onChange={(e) => setSearchInput(e.target.value)}
              />
              <button
                type="submit"
                className="absolute right-1 top-1/2 -translate-y-1/2 w-9 h-9 flex items-center justify-center bg-primary rounded-full text-white hover:bg-gold transition-colors"
              >
                <Search size={16} strokeWidth={2.5} />
              </button>
            </form>
          </div>

          {/* Actions */}
          <div className="flex min-w-0 items-center justify-end space-x-3 sm:space-x-6">
            {isAuthenticated ? (
              <div className="flex items-center space-x-3 sm:space-x-6">
                {/* Admin & Staff Buttons */}
                {isAdmin && (
                  <Link
                    to="/admin"
                    className="hidden lg:flex items-center gap-1.5 px-3 py-1.5 rounded bg-slate-100 text-slate-700 text-sm font-medium hover:bg-slate-200 transition-colors"
                  >
                    <LayoutDashboard className="w-4 h-4" />
                    <span>Admin</span>
                  </Link>
                )}
                {(isAdmin || isStaff) && !isAdmin && (
                  <Link
                    to="/admin/orders"
                    className="hidden lg:flex items-center gap-1.5 px-3 py-1.5 rounded bg-slate-100 text-slate-700 text-sm font-medium hover:bg-slate-200 transition-colors"
                  >
                    <Shield className="w-4 h-4" />
                    <span>Staff</span>
                  </Link>
                )}

                {/* User Profile Dropdown */}
                <div className="relative group">
                  <button className="flex items-center text-[#2A364E] hover:text-gold transition-colors py-2 gap-2">
                    <span className="hidden max-w-[130px] truncate whitespace-nowrap font-sans text-xs font-medium tracking-wide sm:block md:max-w-[180px] md:text-sm min-[1100px]:text-[15px]">
                      {user?.fullName || 'customer'}
                    </span>
                    {user?.avatarUrl ? (
                      <img src={user.avatarUrl} alt="Avatar" className="w-[32px] h-[32px] rounded-full object-cover border border-gray-200" />
                    ) : (
                      <User className="w-[22px] h-[22px]" strokeWidth={2} />
                    )}
                  </button>

                  <div className="absolute right-0 top-full w-56 bg-white border border-gray-100 rounded-lg shadow-xl opacity-0 invisible group-hover:opacity-100 group-hover:visible transition-all duration-300 z-50 py-2">
                    <div className="px-4 py-2 text-sm text-gray-500 border-b border-gray-50 sm:hidden">
                      {user?.fullName}
                    </div>
                    <Link to="/profile" className="block px-4 py-2 text-sm text-gray-700 hover:bg-gray-50 hover:text-primary transition-colors">
                      Quản lý Profile
                    </Link>
                    <Link to="/orders" className="block px-4 py-2 text-sm text-gray-700 hover:bg-gray-50 hover:text-primary transition-colors">
                      Lịch Sử Đặt Hàng
                    </Link>
                    <Link to="/profile/warranties" className="block px-4 py-2 text-sm text-gray-700 hover:bg-gray-50 hover:text-primary transition-colors">
                      Lịch Sử Bảo hành
                    </Link>
                    <div className="border-t border-gray-100 my-1"></div>
                    <button
                      onClick={logout}
                      className="w-full text-left px-4 py-2 text-sm text-red-500 hover:bg-red-50 transition-colors flex items-center"
                    >
                      <LogOut className="w-4 h-4 mr-2" />
                      Đăng xuất
                    </button>
                  </div>
                </div>
              </div>
            ) : (
              <Link to="/login" className="flex items-center text-[#2A364E] hover:text-gold transition-colors gap-2">
                <span className="font-sans text-[15px] font-medium tracking-wide hidden sm:block">Đăng nhập</span>
                <User className="w-[22px] h-[22px]" strokeWidth={2} />
              </Link>
            )}

            <Link to="/cart" className="relative text-[#2A364E] hover:text-gold transition-colors group flex items-center">
              <ShoppingCart className="w-[22px] h-[22px]" strokeWidth={2} />
              {totalQuantity > 0 && (
                <span className="absolute -top-1.5 -right-2 bg-[#E14242] text-white text-[10px] font-bold w-4 h-4 rounded-full flex items-center justify-center">
                  {totalQuantity}
                </span>
              )}
            </Link>
          </div>
        </div>
      </div>
    </header>
  );
}
