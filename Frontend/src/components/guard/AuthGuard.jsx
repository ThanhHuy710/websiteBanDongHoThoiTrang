import { Navigate, useLocation } from 'react-router-dom';
import { useAuth } from '../../contexts/AuthContext';

export default function AuthGuard({ children, requireAdmin, requireStaff }) {
  const { isAuthenticated, isAdmin, isStaff, loading } = useAuth();
  const location = useLocation();

  if (loading) {
    return (
      <div className="flex h-screen w-full items-center justify-center bg-slate-50">
        <div className="animate-spin rounded-full h-10 w-10 border-b-2 border-primary"></div>
      </div>
    );
  }

  // 1. Chưa đăng nhập -> redirect về trang Login, lưu lại `state.from` để quay lại sau
  if (!isAuthenticated) {
    return <Navigate to="/login" state={{ from: location }} replace />;
  }

  // 2. Kiểm tra quyền ADMIN hoặc STAFF
  if (requireAdmin && !isAdmin) {
    return <Navigate to="/" replace />; // hoặc trang unauthorized
  }

  if (requireStaff && !isStaff && !isAdmin) {
    // Admin cũng có thể làm quyền Staff
    return <Navigate to="/" replace />; 
  }

  return <>{children}</>;
}
