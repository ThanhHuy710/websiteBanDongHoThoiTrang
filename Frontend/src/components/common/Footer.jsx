import { Link } from 'react-router-dom';
import { MapPin, Phone, Mail } from 'lucide-react';

export default function Footer() {
  return (
    <footer className="bg-primary text-gray-300 pt-16 pb-8 font-sans">
      <div className="container mx-auto px-4">
        <div className="grid grid-cols-1 md:grid-cols-3 gap-8 mb-12">
          {/* Cột 1: Giới thiệu */}
          <div className="pr-4">
            <h2 className=" text-2xl font-bold text-white mb-5 tracking-wider">
              WATCH STORE
            </h2>
            <p className="text-sm leading-relaxed mb-4 text-justify">
              Hệ thống phân phối đồng hồ chính hãng uy tín hàng đầu. Chúng tôi cam kết mang đến những sản phẩm chất lượng, đẳng cấp cùng với dịch vụ chăm sóc khách hàng chuẩn mực nhất.
            </p>
          </div>

          {/* Cột 2: Hỗ trợ khách hàng */}
          <div>
            <h3 className="text-white font-semibold text-[15px] mb-5 uppercase tracking-wider">Hỗ trợ khách hàng</h3>
            <ul className="space-y-3.5 text-sm">
              <li>
                <Link to="/huong-dan-mua-hang" className="hover:text-gold transition-colors duration-200">
                  Hướng dẫn mua hàng
                </Link>
              </li>
              <li>
                <Link to="/chinh-sach-bao-hanh" className="hover:text-gold transition-colors duration-200">
                  Chính sách bảo hành
                </Link>
              </li>
              <li>
                <Link to="/doi-tra" className="hover:text-gold transition-colors duration-200">
                  Chính sách đổi trả
                </Link>
              </li>
              <li>
                <Link to="/thanh-toan" className="hover:text-gold transition-colors duration-200">
                  Phương thức thanh toán
                </Link>
              </li>
            </ul>
          </div>

          {/* Cột 3: Liên hệ */}
          <div>
            <h3 className="text-white font-semibold text-[15px] mb-5 uppercase tracking-wider">Thông tin liên hệ</h3>
            <ul className="space-y-4 text-sm">
              <li className="flex items-start">
                <MapPin className="w-5 h-5 mr-3 text-gold shrink-0 mt-0.5" />
                <span className="leading-relaxed">TP. Thủ Dầu Một, Bình Dương</span>
              </li>
              <li className="flex items-center">
                <Phone className="w-5 h-5 mr-3 text-gold shrink-0" />
                <a href="tel:1900xxxx" className="hover:text-gold transition-colors duration-200 font-medium">
                  1900.xxxx
                </a>
              </li>
              <li className="flex items-center">
                <Mail className="w-5 h-5 mr-3 text-gold shrink-0" />
                <a href="mailto:contact@watchstore.com" className="hover:text-gold transition-colors duration-200">
                  contact@watchstore.com
                </a>
              </li>
            </ul>
          </div>
        </div>

        {/* Copyright */}
        <div className="border-t border-gray-700/50 pt-6 text-center text-sm text-gray-400">
          <p>&copy; {new Date().getFullYear()} WATCH STORE. Tất cả các quyền được bảo lưu.</p>
        </div>
      </div>
    </footer>
  );
}
