import { Link } from "react-router-dom";

export default function NotFound() {
  return (
    <main className="grid min-h-screen place-items-center bg-slate-50 px-6 py-24 sm:py-32 lg:px-8">
      <div className="text-center">
        <p className="text-5xl font-semibold text-danger">404</p>
        <h1 className="mt-4 text-5xl  font-bold tracking-tight text-primary sm:text-7xl">
          Không tìm thấy trang
        </h1>
        <p className="mt-6 text-lg font-medium text-gray-500 sm:text-xl">
          Xin lỗi, chúng tôi không thể tìm thấy trang bạn đang tìm kiếm.
        </p>
        <div className="mt-10 flex items-center justify-center gap-x-6">
          <Link
            to="/"
            className="rounded-luxury bg-primary px-5 py-3 text-sm font-semibold text-white shadow-card hover:bg-gold hover:text-primary transition-all duration-300"
          >
            Quay về Trang chủ
          </Link>
          <Link
            to="/contact"
            className="text-sm font-semibold text-primary hover:text-gold transition-colors duration-300"
          >
            Liên hệ hỗ trợ <span aria-hidden="true">&rarr;</span>
          </Link>
        </div>
      </div>
    </main>
  );
}