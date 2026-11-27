import { BrowserRouter, Routes, Route, useLocation } from "react-router-dom";
import { Toaster } from "react-hot-toast";
import { AuthProvider } from "./contexts/AuthContext";
import MainLayout from "./layouts/MainLayout";
import HomePage from "./pages/home/HomePage";
import NotFoundPage from "./pages/public/NotFoundPage";
import LoginPages from "./pages/auth/LoginPage";
import RegisterPages from "./pages/auth/RegisterPage";
import CallBack from "./pages/auth/CallBack";
import ProductDetailPage from "./pages/product/ProductDetailPage";
import ProductListing from "./pages/product/ProductListing";
import CartPage from "./pages/cart/CartPage";
import CheckoutPage from './pages/checkout/CheckoutPage';
import PaymentResult from './pages/checkout/PaymentResult';
import OrderDetailPage from './pages/order/OrderDetailPage';
import OrderHistoryPage from "./pages/order/OrderHistoryPage";
import BlogDetailPage from "./pages/blog/BlogDetailPage";
import ListBlogsPage from "./pages/blog/ListBlogsPage";
import ProfilePage from "./pages/profile/ProfilePage";
import CustomerWarranty from "./pages/profile/CustomerWarranty";
import WarrantyHistoryPage from "./pages/profile/WarrantyHistoryPage";
import WarrantyDetailPage from "./pages/profile/WarrantyDetailPage";
import WarrantyPolicyPage from "./pages/public/WarrantyPolicyPage";

import AdminLayout from "./layouts/AdminLayout";
import AuthGuard from "./components/guard/AuthGuard";

import UserManagement from "./pages/admin/UserManagement";
import OrderFulfillment from "./pages/admin/OrderFulfillment";
import OrderReturnManagement from "./pages/admin/OrderReturnManagement";
import ProductManagement from "./pages/admin/ProductManagement";
import AdminDashboard from "./pages/admin/Dashboard";
import BlogManagement from "./pages/admin/BlogManagement";
import ReviewManagement from "./pages/admin/ReviewManagement";
import DiscountManagement from "./pages/admin/DiscountManagement";
import SupplierManagement from "./pages/admin/SupplierManagement";
import ImportTicketManagement from "./pages/admin/ImportTicketManagement";
import InventoryList from "./pages/admin/InventoryManagement";
import CategoryManagement from "./pages/admin/CategoryManagement";
import AdminWarranty from "./pages/admin/WarrantyManagement";
import SiteSettings from "./pages/admin/SiteSettings";
import AccessoryManagement from "./pages/admin/AccessoryManagement";

import TransferDashboard from "./pages/admin/InventoryTransfer/TransferDashboard";
import TransferList from "./pages/admin/InventoryTransfer/TransferList";

import AttributeManagement from "./pages/admin/AttributeManagement";
import BrandService from "./services/BrandService";
import MovementTypeService from "./services/MovementTypeService";
import StyleService from "./services/StyleService";
import GlassMaterialService from "./services/GlassMaterialService";
import WatchTypeService from "./services/WatchTypeService";
import DialShapeService from "./services/DialShapeService";

import ScrollToTop from "./components/common/ScrollToTop";
import ChatbotWidget from "./components/chat/ChatbotWidget";

const CustomerChatbot = () => {
  const { pathname } = useLocation();
  const isAdminRoute = pathname === "/admin" || pathname.startsWith("/admin/");
  const isLoginRoute = pathname === "/login";

  return isAdminRoute || isLoginRoute ? null : <ChatbotWidget />;
};
//chứa router điều hướng
function App() {
  return (
    <AuthProvider>
      <Toaster
        position="bottom-right"
        toastOptions={{
          style: { background: '#1e293b', color: '#fff' }
        }}
      />
      <BrowserRouter>
        <ScrollToTop />
        <CustomerChatbot />
        <Routes>
          <Route element={<MainLayout />}>
            <Route path="/" element={<HomePage />} />
            <Route path="/products" element={<ProductListing />} />
            <Route path="/product/:id" element={<ProductDetailPage />} />
            <Route path="/cart" element={<CartPage />} />
            <Route path="/checkout" element={<CheckoutPage />} />
            <Route path="/payment-result" element={<PaymentResult />} />
            <Route path="/order/:id" element={<OrderDetailPage />} />
            <Route path="/orders" element={<OrderHistoryPage />} />
            <Route path="/tin-tuc" element={<ListBlogsPage />} />
            <Route path="/blog/:slug" element={<BlogDetailPage />} />
            <Route path="/chinh-sach-bao-hanh" element={<WarrantyPolicyPage />} />
            <Route path="/profile" element={<AuthGuard><ProfilePage /></AuthGuard>} />
            <Route path="/kiem-tra-bao-hanh" element={<AuthGuard><CustomerWarranty /></AuthGuard>} />
            <Route path="/profile/warranties" element={<AuthGuard><WarrantyHistoryPage /></AuthGuard>} />
            <Route path="/profile/warranties/:id" element={<AuthGuard><WarrantyDetailPage /></AuthGuard>} />
          </Route>
          
          <Route path="*" element={<NotFoundPage />} />
          <Route path="/login" element={<LoginPages />} />
          <Route path="/register" element={<RegisterPages />} />
          <Route path="/callback" element={<CallBack />} />
          
          {/* Admin Routes */}
          <Route element={<AuthGuard requireStaff={true}><AdminLayout /></AuthGuard>}>
            <Route path="/admin" element={<AuthGuard requireAdmin={true}><AdminDashboard /></AuthGuard>} />
            <Route path="/admin/orders" element={<OrderFulfillment />} />
            <Route path="/admin/order-returns" element={<OrderReturnManagement />} />
            <Route path="/admin/products" element={<AuthGuard requireAdmin={true}><ProductManagement /></AuthGuard>} />
            <Route path="/admin/accessories" element={<AuthGuard requireAdmin={true}><AccessoryManagement /></AuthGuard>} />
            <Route path="/admin/categories" element={<AuthGuard requireAdmin={true}><CategoryManagement /></AuthGuard>} />
            <Route path="/admin/warranty-claims" element={<AdminWarranty />} />
            <Route path="/admin/site-settings" element={<AuthGuard requireAdmin={true}><SiteSettings /></AuthGuard>} />
            <Route path="/admin/attributes/brands" element={<AuthGuard requireAdmin={true}><AttributeManagement title="Thương hiệu" service={BrandService} isBrand /></AuthGuard>} />
            <Route path="/admin/attributes/movement-types" element={<AuthGuard requireAdmin={true}><AttributeManagement title="Loại chuyển động" service={MovementTypeService} /></AuthGuard>} />
            <Route path="/admin/attributes/styles" element={<AuthGuard requireAdmin={true}><AttributeManagement title="Kiểu dáng" service={StyleService} /></AuthGuard>} />
            <Route path="/admin/attributes/glass-materials" element={<AuthGuard requireAdmin={true}><AttributeManagement title="Chất liệu kính" service={GlassMaterialService} /></AuthGuard>} />
            <Route path="/admin/attributes/watch-types" element={<AuthGuard requireAdmin={true}><AttributeManagement title="Loại đồng hồ" service={WatchTypeService} /></AuthGuard>} />
            <Route path="/admin/attributes/dial-shapes" element={<AuthGuard requireAdmin={true}><AttributeManagement title="Hình dáng mặt số" service={DialShapeService} /></AuthGuard>} />
            <Route path="/admin/users" element={<AuthGuard requireAdmin={true}><UserManagement /></AuthGuard>} />
            <Route path="/admin/blogs" element={<AuthGuard requireAdmin={true}><BlogManagement /></AuthGuard>} />
            <Route path="/admin/reviews" element={<AuthGuard requireAdmin={true}><ReviewManagement /></AuthGuard>} />
            <Route path="/admin/discounts" element={<AuthGuard requireAdmin={true}><DiscountManagement /></AuthGuard>} />
            <Route path="/admin/suppliers" element={<AuthGuard requireAdmin={true}><SupplierManagement /></AuthGuard>} />
            <Route path="/admin/import-tickets" element={<AuthGuard requireAdmin={true}><ImportTicketManagement /></AuthGuard>} />
            <Route path="/admin/inventory" element={<AuthGuard requireAdmin={true}><InventoryList /></AuthGuard>} />
            
            <Route path="/admin/transfers/dashboard" element={<TransferDashboard />} />
            <Route path="/admin/transfers/list" element={<TransferList />} />
          </Route>
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
}

export default App;
