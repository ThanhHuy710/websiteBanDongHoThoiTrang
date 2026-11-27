import { useState } from 'react';
import { Gem, Menu, Watch, X } from 'lucide-react';
import { Link, NavLink, useLocation } from 'react-router-dom';

const WATCH_CATEGORY_ID =
  import.meta.env.VITE_WATCH_CATEGORY_ID ||
  'd9be03a6-d260-4a0e-a911-3fb4c451debf';

const ACCESSORY_CATEGORY_ID =
  import.meta.env.VITE_ACCESSORY_CATEGORY_ID ||
  '86ba938a-9b26-4c4f-99ef-ee44e24f7ad0';

const navItems = [
  { path: '/kiem-tra-bao-hanh', label: 'KIỂM TRA BẢO HÀNH' },
  { path: '/chinh-sach-bao-hanh', label: 'CHÍNH SÁCH BẢO HÀNH' },
  { path: '/tin-tuc', label: 'TIN TỨC' },
];

export default function Navbar() {
  const location = useLocation();
  const [mobileOpen, setMobileOpen] = useState(false);
  const selectedCategoryId = new URLSearchParams(location.search).get('categoryId');

  const categoryLinkClass = (categoryId) =>
    `inline-flex items-center gap-2 py-3.5 font-medium tracking-wide text-[15px] whitespace-nowrap transition-colors duration-200 ${
      location.pathname === '/products' && selectedCategoryId === categoryId
        ? 'text-gold'
        : 'text-white hover:text-gold'
    }`;

  return (
    <nav className="sticky top-0 z-40 bg-primary text-white shadow-md font-sans">
      <div className="container mx-auto px-4">
        <div className="flex min-h-12 items-center justify-between md:hidden">
          <span className="inline-flex items-center gap-2 text-sm font-bold tracking-wide text-gold">
            <Watch size={18} /> DANH MỤC
          </span>
          <button
            type="button"
            aria-label={mobileOpen ? 'Đóng menu điều hướng' : 'Mở menu điều hướng'}
            aria-expanded={mobileOpen}
            onClick={() => setMobileOpen((current) => !current)}
            className="rounded-lg p-2 text-white transition hover:bg-white/10 hover:text-gold"
          >
            {mobileOpen ? <X size={22} /> : <Menu size={22} />}
          </button>
        </div>

        <ul className="hidden items-center justify-center gap-5 md:flex lg:gap-8 xl:gap-10">
          <li>
            <Link
              to={`/products?categoryId=${WATCH_CATEGORY_ID}`}
              className={categoryLinkClass(WATCH_CATEGORY_ID)}
            >
              <Watch size={18} aria-hidden="true" />
              ĐỒNG HỒ
            </Link>
          </li>

          <li>
            <Link
              to={`/products?categoryId=${ACCESSORY_CATEGORY_ID}`}
              className={categoryLinkClass(ACCESSORY_CATEGORY_ID)}
            >
              <Gem size={18} aria-hidden="true" />
              PHỤ KIỆN
            </Link>
          </li>

          {navItems.map((item) => (
            <li key={item.path}>
              <NavLink
                to={item.path}
                className={({ isActive }) =>
                  `block whitespace-nowrap py-3.5 font-medium tracking-wide text-[15px] transition-colors duration-200 ${
                    isActive ? 'text-gold' : 'hover:text-gold'
                  }`
                }
              >
                {item.label}
              </NavLink>
            </li>
          ))}
        </ul>

        {mobileOpen && (
          <ul className="space-y-1 border-t border-white/10 py-3 md:hidden">
            <li>
              <Link
                to={`/products?categoryId=${WATCH_CATEGORY_ID}`}
                onClick={() => setMobileOpen(false)}
                className={`flex items-center gap-3 rounded-lg px-3 py-3 text-sm font-semibold transition ${
                  location.pathname === '/products' && selectedCategoryId === WATCH_CATEGORY_ID
                    ? 'bg-white/10 text-gold'
                    : 'hover:bg-white/10 hover:text-gold'
                }`}
              >
                <Watch size={18} /> ĐỒNG HỒ
              </Link>
            </li>
            <li>
              <Link
                to={`/products?categoryId=${ACCESSORY_CATEGORY_ID}`}
                onClick={() => setMobileOpen(false)}
                className={`flex items-center gap-3 rounded-lg px-3 py-3 text-sm font-semibold transition ${
                  location.pathname === '/products' && selectedCategoryId === ACCESSORY_CATEGORY_ID
                    ? 'bg-white/10 text-gold'
                    : 'hover:bg-white/10 hover:text-gold'
                }`}
              >
                <Gem size={18} /> PHỤ KIỆN
              </Link>
            </li>
            {navItems.map((item) => (
              <li key={item.path}>
                <NavLink
                  to={item.path}
                  onClick={() => setMobileOpen(false)}
                  className={({ isActive }) =>
                    `block rounded-lg px-3 py-3 text-sm font-semibold transition ${
                      isActive ? 'bg-white/10 text-gold' : 'hover:bg-white/10 hover:text-gold'
                    }`
                  }
                >
                  {item.label}
                </NavLink>
              </li>
            ))}
          </ul>
        )}
      </div>
    </nav>
  );
}
