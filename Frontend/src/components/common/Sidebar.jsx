import { NavLink, Link } from 'react-router-dom';
import {
  LayoutDashboard,
  PackageSearch,
  ShoppingCart,
  Users,
  Settings,
  LogOut
} from 'lucide-react';

const menuItems = [
  { path: '/admin', label: 'Layout Dashboard', icon: LayoutDashboard, exact: true },
  { path: '/admin/products', label: 'Quản lý Sản phẩm', icon: PackageSearch },
  { path: '/admin/orders', label: 'Quản lý Đơn hàng', icon: ShoppingCart },
  { path: '/admin/customers', label: 'Quản lý Khách hàng', icon: Users },
  { path: '/admin/settings', label: 'Cài đặt Hệ thống', icon: Settings },
];

export default function Sidebar() {
  return (
    <aside className="w-64 h-screen bg-primary flex flex-col font-sans shadow-xl shrink-0 sticky top-0 overflow-y-auto">
      {/* Logo Area */}
      <div className="h-20 flex items-center justify-center border-b border-white/10 shrink-0">
        <Link to="/admin" className="text-white  font-bold text-2xl tracking-wider">
          WATCH<span className="text-gold">ADMIN</span>
        </Link>
      </div>

      {/* Navigation Menu */}
      <nav className="flex-1 py-6 px-4">
        <ul className="space-y-2">
          {menuItems.map((item) => (
            <li key={item.path}>
              <NavLink
                to={item.path}
                end={item.exact}
                className={({ isActive }) =>
                  `flex items-center px-4 py-3.5 rounded-luxury transition-all duration-200 group ${isActive
                    ? 'bg-white/10 text-gold shadow-sm'
                    : 'text-gray-300 hover:bg-white/5 hover:text-gold'
                  }`
                }
              >
                <item.icon className={`w-5 h-5 mr-3 shrink-0 transition-colors ${
                  // Option: có thể thêm class dựa vào isActive nếu cần (thay đổi độ đậm màu icon)
                  ""
                  }`} />
                <span className="font-medium text-[15px]">{item.label}</span>
              </NavLink>
            </li>
          ))}
        </ul>
      </nav>

      {/* Footer Area / Logout */}
      <div className="p-4 border-t border-white/10 shrink-0 mt-auto">
        <button
          className="flex items-center w-full px-4 py-3 text-gray-300 hover:text-danger hover:bg-white/5 rounded-luxury transition-colors duration-200"
          onClick={() => console.log('Đăng xuất admin')}
        >
          <LogOut className="w-5 h-5 mr-3 shrink-0" />
          <span className="font-medium text-[15px]">Đăng xuất</span>
        </button>
      </div>
    </aside>
  );
}
