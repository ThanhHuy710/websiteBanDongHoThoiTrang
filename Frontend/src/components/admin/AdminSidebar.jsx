import { useState, useEffect } from "react";
import { NavLink, useLocation, useNavigate } from "react-router-dom";
import {
  LayoutDashboard,
  Users,
  Box,
  ClipboardList,
  LogOut,
  Menu,
  Database,
  Home,
  FileText,
  MessageSquare,
  Truck,
  ChevronDown,
  Tag,
  Settings,
  PackageX
} from "lucide-react";
import { useAuth } from "../../contexts/AuthContext";

const AdminSidebar = ({ collapsed, onToggle }) => {
  const location = useLocation();
  const navigate = useNavigate();
  const { user, isAdmin, isStaff, logout } = useAuth();

  const allNavItems = [
    {
      to: "/admin",
      icon: <LayoutDashboard size={20} />,
      label: "Bảng điều khiển",
      visible: isAdmin,
    },
    {
      to: "/admin/users",
      icon: <Users size={20} />,
      label: "Quản lý Người dùng",
      visible: isAdmin,
    },
    {
      id: "products",
      icon: <Box size={20} />,
      label: "Quản lý sản phẩm",
      visible: isAdmin,
      children: [
        { to: "/admin/products", label: "Đồng hồ" },
        { to: "/admin/accessories", label: "Phụ kiện" },
        { to: "/admin/categories", label: "Danh mục" },
        { to: "/admin/attributes/brands", label: "Thương hiệu" },
        { to: "/admin/attributes/movement-types", label: "Loại chuyển động" },
        { to: "/admin/attributes/styles", label: "Kiểu dáng" },
        { to: "/admin/attributes/glass-materials", label: "Chất liệu kính" },
        { to: "/admin/attributes/watch-types", label: "Loại đồng hồ" },
        { to: "/admin/attributes/dial-shapes", label: "Hình dáng mặt số" },
      ]
    },
    {
      to: "/admin/warranty-claims",
      icon: <ClipboardList size={20} />,
      label: "Yêu cầu bảo hành",
      visible: isAdmin || isStaff,
    },
    {
      to: "/admin/orders",
      icon: <ClipboardList size={20} />,
      label: "Duyệt đơn hàng",
      visible: isAdmin || isStaff,
    },
    {
      to: "/admin/order-returns",
      icon: <PackageX size={20} />,
      label: "Hàng hoàn / Bị bom",
      visible: isAdmin || isStaff,
    },
    {
      to: "/admin/blogs",
      icon: <FileText size={20} />,
      label: "Quản lý Bài viết",
      visible: isAdmin,
    },
    {
      to: "/admin/reviews",
      icon: <MessageSquare size={20} />,
      label: "Quản lý Đánh giá",
      visible: isAdmin,
    },
    {
      to: "/admin/discounts",
      icon: <Tag size={20} />,
      label: "Quản lý Mã Giảm Giá",
      visible: isAdmin,
    },
    {
      id: "warehouse",
      icon: <Database size={20} />,
      label: "Quản lý Kho",
      visible: isAdmin,
      children: [
        { to: "/admin/inventory", label: "Danh sách kho hàng" },
        { to: "/admin/import-tickets", label: "Phiếu nhập kho" },
        { to: "/admin/suppliers", label: "Nhà cung cấp" },
      ]
    },
    {
      to: "/admin/transfers/dashboard",
      icon: <Truck size={20} />,
      label: "Xin hàng (Luân chuyển)",
      visible: isAdmin || isStaff,
    },
    {
      to: "/admin/transfers/list",
      icon: <ClipboardList size={20} />,
      label: "Duyệt & Quản lý phiếu",
      visible: isAdmin || isStaff,
    },
    {
      to: "/admin/site-settings",
      icon: <Settings size={20} />,
      label: "Cài đặt giao diện",
      visible: isAdmin,
    },
  ];

  const authorizedNavItems = allNavItems.filter((item) => item.visible);

  const [expandedMenus, setExpandedMenus] = useState(() => {
    const initial = {};
    authorizedNavItems.forEach(item => {
      if (item.children && item.children.some(child => location.pathname === child.to || location.pathname.startsWith(child.to + '/'))) {
        initial[item.id] = true;
      }
    });
    return initial;
  });

  useEffect(() => {
    // eslint-disable-next-line react-hooks/set-state-in-effect
    setExpandedMenus(prev => {
      const next = { ...prev };
      let changed = false;
      authorizedNavItems.forEach(item => {
        if (item.children && item.children.some(child => location.pathname === child.to || location.pathname.startsWith(child.to + '/'))) {
          if (next[item.id] === undefined) {
            next[item.id] = true;
            changed = true;
          }
        }
      });
      return changed ? next : prev;
    });
  // authorizedNavItems is derived during render; pathname is the only trigger needed here.
  // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [location.pathname]);

  const handleLogout = async () => {
    await logout();
    navigate("/login");
  };

  const toggleSubmenu = (id) => {
    if (collapsed) onToggle(); // Expand sidebar if clicking a submenu while collapsed
    setExpandedMenus(prev => ({
      ...prev,
      [id]: !prev[id]
    }));
  };

  const itemClass = (active) =>
    `flex items-center rounded-xl transition-all duration-300 ${collapsed ? "justify-center px-3 py-3" : "gap-3 px-3 py-3"} ${active
      ? "bg-slate-800 text-white shadow-sm font-bold"
      : "text-slate-600 hover:bg-slate-100 font-medium"
    }`;

  const userName = user?.fullName || "Quản trị viên";
  const userRole = isAdmin ? "ADMIN" : (isStaff ? "STAFF" : "");
  const avatarUrl = `https://ui-avatars.com/api/?name=${encodeURIComponent(userName)}&background=random&color=fff&size=128`;

  return (
    <aside
      className={`h-screen shrink-0 border-r border-gray-200 bg-white shadow-sm z-50 transition-all duration-300 flex flex-col justify-between ${collapsed ? "w-[68px]" : "w-64 max-xl:[@media(orientation:landscape)]:w-56"}`}
    >
      <div className="flex min-h-0 flex-1 flex-col gap-2 overflow-hidden p-4 max-xl:[@media(orientation:landscape)]:p-2.5">
        {/* LOGO */}
        <div
          className={`flex items-center ${collapsed ? "justify-center" : "justify-between"} py-2 mb-4`}
        >
          {!collapsed && (
            <div className="flex items-center gap-3">
              <div className="w-10 h-10 bg-primary rounded-xl flex items-center justify-center text-white shadow-sm">
                <Database size={20} strokeWidth={2.5} />
              </div>
              <div>
                <h1 className=" font-bold text-primary text-lg leading-tight">
                  ADMIN
                </h1>
                <p className="text-xs text-gray-500 font-medium">
                  Trang quản trị
                </p>
              </div>
            </div>
          )}
          <button
            onClick={onToggle}
            className="p-2 text-gray-400 hover:bg-slate-100 hover:text-primary rounded-lg transition-colors outline-none"
          >
            <Menu size={20} strokeWidth={2.5} />
          </button>
        </div>

        {/* MENU ITEMS */}
        <nav className={`min-h-0 flex-1 space-y-1 overflow-y-auto overflow-x-hidden ${collapsed ? "pr-0 [scrollbar-width:none] [&::-webkit-scrollbar]:hidden" : "pr-1 custom-scrollbar"}`}>
          {authorizedNavItems.map((item) => {
            if (item.children) {
              const isChildActive = item.children.some(child => location.pathname === child.to || location.pathname.startsWith(child.to + '/'));
              const isExpanded = !!expandedMenus[item.id];

              return (
                <div key={item.id} className="space-y-1">
                  <button
                    onClick={() => toggleSubmenu(item.id)}
                    className={`w-full flex items-center rounded-xl transition-all duration-300 ${collapsed ? "justify-center p-3" : "justify-between px-3 py-3"} ${isChildActive
                        ? "bg-slate-800 text-white shadow-sm font-bold"
                        : "text-slate-600 hover:bg-slate-100 font-medium"
                      }`}
                    title={collapsed ? item.label : ""}
                  >
                    <div className="flex items-center gap-3">
                      <div className="shrink-0">{item.icon}</div>
                      {!collapsed && (
                        <span className="text-sm whitespace-nowrap">
                          {item.label}
                        </span>
                      )}
                    </div>
                    {!collapsed && (
                      <ChevronDown
                        size={16}
                        className={`transition-transform duration-300 ${isExpanded ? "rotate-180" : ""}`}
                      />
                    )}
                  </button>

                  {/* Submenu items */}
                  {!collapsed && isExpanded && (
                    <div className="pl-11 space-y-1 mt-1">
                      {item.children.map((child) => {
                        const active = location.pathname === child.to;
                        return (
                          <NavLink
                            key={child.to}
                            to={child.to}
                            className={`block py-2 px-3 text-sm rounded-lg transition-colors ${active
                                ? "text-primary font-bold bg-primary/5"
                                : "text-slate-500 hover:text-primary hover:bg-slate-50"
                              }`}
                          >
                            {child.label}
                          </NavLink>
                        );
                      })}
                    </div>
                  )}
                </div>
              );
            }

            const active = (location.pathname.startsWith(item.to) && item.to !== "/admin") || (item.to === "/admin" && location.pathname === "/admin");
            return (
              <NavLink
                key={item.to}
                to={item.to}
                className={() => itemClass(active)}
                title={collapsed ? item.label : ""}
              >
                <div className="shrink-0">{item.icon}</div>
                {!collapsed && (
                  <span className="text-sm whitespace-nowrap transition-all">
                    {item.label}
                  </span>
                )}
              </NavLink>
            );
          })}
        </nav>
      </div>

      {/* USER INFO & TOOLS */}
      <div className="p-4 border-t border-gray-200 flex flex-col gap-3">
        <NavLink
          to="/"
          className={() => itemClass(location.pathname === "/")}
          title={collapsed ? "Quay lại trang chủ" : ""}
        >
          <div className="shrink-0"><Home size={20} /></div>
          {!collapsed && (
            <span className="text-sm whitespace-nowrap transition-all">
              Quay lại trang chủ
            </span>
          )}
        </NavLink>
        <div
          className={`flex items-center gap-2 ${collapsed ? "flex-col" : "justify-between px-2"}`}
        >
          <div
            className={`flex items-center gap-3 p-2 rounded-xl flex-1 ${collapsed ? "justify-center" : "px-3"}`}
          >
            <img
              alt="Avatar"
              className="w-9 h-9 rounded-full object-cover border border-gray-200"
              src={avatarUrl}
            />
            {!collapsed && (
              <div className="text-left overflow-hidden">
                <p className="text-sm font-bold text-gray-700 truncate">
                  {userName}
                </p>
                <p className="text-[10px] text-gray-500 uppercase truncate">
                  {userRole}
                </p>
              </div>
            )}
          </div>

          <button
            onClick={handleLogout}
            className="p-2 text-gray-400 hover:text-danger hover:bg-red-50 rounded-lg transition-colors outline-none"
            title="Đăng xuất"
          >
            <LogOut size={20} className="rotate-180" />
          </button>
        </div>
      </div>
    </aside>
  );
};

export default AdminSidebar;
