import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Package, XCircle, Eye, ShoppingBag, CreditCard, CheckCircle } from 'lucide-react';
import OrderService from '../../services/OrderService';
import PaymentService from '../../services/PaymentService';
import { useAuth } from '../../contexts/AuthContext';
import Button from '../../components/ui/Button';
import LoadingSpinner from '../../components/ui/LoadingSpinner';
import Pagination from '../../components/ui/Pagination';
import toast from 'react-hot-toast';
import ConfirmModal from '../../components/ui/ConfirmModal';
import useConfirmDialog from '../../hooks/useConfirmDialog';

export default function OrderHistoryPage() {
  const { requestConfirm, confirmDialogProps } = useConfirmDialog();
  const { user } = useAuth();
  const [orders, setOrders] = useState([]);
  const [isLoading, setIsLoading] = useState(true);
  const [currentPage, setCurrentPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const pageSize = 10;

  const fetchOrders = async (page) => {
    if (!user || !user.id)
      return;

    try {
      setIsLoading(true);
      //lấy ds order
      const response = await OrderService.getUserOrders(user.id, page, pageSize);
      const pageResult = response.data;
      if (pageResult) {
        setOrders(pageResult.data || []);
        setTotalPages(pageResult.totalPages || 0);
        setTotalElements(pageResult.totalElements || 0);
      }
    } catch (error) {
      console.error("Lỗi tải danh sách đơn hàng:", error);
      toast.error("Không thể tải danh sách đơn hàng.");
    } finally {
      setIsLoading(false);
    }
  };

  useEffect(() => {
    // eslint-disable-next-line react-hooks/set-state-in-effect
    fetchOrders(currentPage);
  // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [user, currentPage]);

  //xác nhận hủy đơn ..gọi api của khách hàng(CUSTOMER)
  const handleCancelOrder = async (orderId) => {
    const confirmed = await requestConfirm({
      title: 'Hủy đơn hàng',
      message: 'Bạn có chắc chắn muốn hủy đơn hàng này không?',
      confirmText: 'Hủy đơn',
      variant: 'danger',
    });
    if (!confirmed) return;

    try {
      await OrderService.cancel(orderId);
      toast.success("Hủy đơn hàng thành công.");
      fetchOrders(currentPage);
    } catch (error) {
      console.error("Lỗi khi hủy đơn:", error);
      toast.error(error.response?.data?.message || "Lỗi khi hủy đơn hàng.");
    }
  };

  //xác nhận nhận hàng ...api khách hàng
  const handleConfirmReceived = async (orderId) => {
    const confirmed = await requestConfirm({
      title: 'Xác nhận nhận hàng',
      message: 'Đơn hàng đã đến tay bạn chưa? Xác nhận đã nhận hàng?',
      confirmText: 'Đã nhận hàng',
    });
    if (!confirmed) return;

    try {
      await OrderService.confirmReceived(orderId);
      toast.success("Đã xác nhận nhận hàng. Cảm ơn bạn đã mua sắm!");
      fetchOrders(currentPage);
    } catch (error) {
      console.error("Lỗi khi xác nhận nhận hàng:", error);
      toast.error(error.response?.data?.message || "Lỗi khi xác nhận nhận hàng.");
    }
  };

  //thử lại thanh toán
  const handleRetryPayment = async (orderId, amount) => {
    try {
      toast.loading("Đang tạo URL thanh toán...", { id: "payment" });
      const res = await PaymentService.createPaymentUrl(orderId, amount);
      if (res.success) {
        toast.dismiss("payment");
        window.location.href = res.data;
      } else {
        toast.error("Không thể tạo URL thanh toán. Vui lòng thử lại sau.", { id: "payment" });
      }
    } catch (error) {
      console.error("Lỗi khi tạo URL thanh toán:", error);
      toast.error("Đã xảy ra lỗi hệ thống.", { id: "payment" });
    }
  };

  const formatPrice = (price) => {
    return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(price || 0);
  };

  const formatDate = (dateString) => {
    if (!dateString) return "";
    const date = new Date(dateString);
    return date.toLocaleDateString('vi-VN', {
      hour: '2-digit', minute: '2-digit',
      day: '2-digit', month: '2-digit', year: 'numeric'
    });
  };

  const getStatusBadge = (status) => {
    switch (status) {
      case 'PENDING':
        return <span className="bg-yellow-100 text-yellow-800 text-xs font-medium px-2.5 py-1 rounded-luxury border border-yellow-300">Chờ xử lý</span>;
      case 'PROCESSING':
        return <span className="bg-blue-100 text-blue-800 text-xs font-medium px-2.5 py-1 rounded-luxury border border-blue-300">Đang xử lý</span>;
      case 'SHIPPED':
        return <span className="bg-indigo-100 text-indigo-800 text-xs font-medium px-2.5 py-1 rounded-luxury border border-indigo-300">Đang giao hàng</span>;
      case 'DELIVERED':
        return <span className="bg-green-100 text-green-800 text-xs font-medium px-2.5 py-1 rounded-luxury border border-green-300">Đã giao hàng</span>;
      case 'CANCELLED':
        return <span className="bg-gray-100 text-gray-800 text-xs font-medium px-2.5 py-1 rounded-luxury border border-gray-300">Đã huỷ</span>;
      case 'PAYMENT_FAILED':
        return <span className="bg-red-100 text-red-800 text-xs font-medium px-2.5 py-1 rounded-luxury border border-red-300">Thanh toán lỗi</span>;
      case 'RETURNED':
        return <span className="bg-amber-100 text-amber-800 text-xs font-medium px-2.5 py-1 rounded-luxury border border-amber-300">Đang hoàn về cửa hàng</span>;
      case 'RESTOCKED':
        return <span className="bg-slate-100 text-slate-700 text-xs font-medium px-2.5 py-1 rounded-luxury border border-slate-300">Đã hoàn về cửa hàng</span>;
      default:
        return <span className="bg-gray-100 text-gray-800 text-xs font-medium px-2.5 py-1 rounded-luxury border border-gray-300">{status}</span>;
    }
  };

  if (isLoading && orders.length === 0) {
    return (
      <div className="min-h-[60vh] flex items-center justify-center bg-slate-50">
        <LoadingSpinner />
      </div>
    );
  }

  return (
    <section className="bg-slate-50 py-8 antialiased md:py-16 min-h-screen">
      <div className="mx-auto max-w-6xl px-4 2xl:px-0">

        <div className="mb-6 flex items-center justify-between">
          <div>
            <h2 className="text-2xl  font-bold text-primary flex items-center gap-2">
              <ShoppingBag className="w-6 h-6 text-gold" />
              Lịch sử đặt hàng
            </h2>
            <p className="text-sm text-gray-500 font-sans mt-1">Quản lý và theo dõi các đơn hàng của bạn</p>
          </div>
        </div>

        {orders.length === 0 ? (
          <div className="bg-white rounded-luxury shadow-card border border-gray-100 p-12 flex flex-col items-center justify-center text-center">
            <Package className="w-16 h-16 text-gray-300 mb-4" />
            <h3 className="text-xl  text-primary mb-2">Bạn chưa có đơn hàng nào</h3>
            <p className="text-gray-500 mb-6 font-sans">Hãy khám phá các sản phẩm tuyệt vời của chúng tôi nhé!</p>
            <Link to="/">
              <Button variant="primary">Mua sắm ngay</Button>
            </Link>
          </div>
        ) : (
          <div className="bg-white rounded-luxury shadow-card border border-gray-100 overflow-hidden">
            <div className="overflow-x-auto">
              <table className="w-full text-sm text-left text-gray-500 font-sans">
                <thead className="text-xs text-gray-700 uppercase bg-gray-50 border-b border-gray-100">
                  <tr>
                    <th scope="col" className="px-6 py-4">Mã đơn hàng</th>
                    <th scope="col" className="px-6 py-4">Ngày đặt</th>
                    <th scope="col" className="px-6 py-4">Tổng tiền</th>
                    <th scope="col" className="px-6 py-4">Trạng thái</th>
                    <th scope="col" className="px-6 py-4 text-center">Thao tác</th>
                  </tr>
                </thead>
                <tbody>
                  {/* map */}
                  {orders.map((order) => (
                    <tr key={order.id} className="bg-white border-b border-gray-50 hover:bg-slate-50 transition-colors">
                      <td className="px-6 py-4 font-medium text-gray-900 whitespace-nowrap">
                        #{order.id.split('-')[0].toUpperCase()}
                      </td>
                      <td className="px-6 py-4">
                        {formatDate(order.createdAt)}
                      </td>
                      <td className="px-6 py-4 font-medium text-danger">
                        {formatPrice(order.totalAmount)}
                      </td>
                      <td className="px-6 py-4">
                        {getStatusBadge(order.status)}
                      </td>
                      <td className="px-6 py-4 flex items-center justify-center gap-3">
                        <Link to={`/order/${order.id}`} className="text-primary hover:text-gold transition-colors flex items-center gap-1" title="Xem chi tiết">
                          <Eye className="w-4 h-4" />
                          <span className="text-xs hidden sm:inline">Chi tiết</span>
                        </Link>
                        {/* khối xử lý cập nhật và hiển thị */}
                        {order.status === 'PENDING' && (
                          <button
                            onClick={() => handleCancelOrder(order.id)}
                            className="text-danger hover:text-red-800 transition-colors flex items-center gap-1"
                            title="Hủy đơn hàng"
                          >
                            <XCircle className="w-4 h-4" />
                            <span className="text-xs hidden sm:inline">Hủy đơn</span>
                          </button>
                        )}

                        {order.status === 'SHIPPED' && (
                          <button
                            onClick={() => handleConfirmReceived(order.id)}
                            className="inline-flex items-center gap-1.5 px-3 py-1.5 bg-green-600 text-white hover:bg-green-700 rounded-luxury text-xs font-medium transition-colors"
                            title="Xác nhận đã nhận hàng"
                          >
                            <CheckCircle className="w-3.5 h-3.5" />
                            Đã nhận hàng
                          </button>
                        )}

                        {order.status === 'PAYMENT_FAILED' && (
                          <button
                            onClick={() => handleRetryPayment(order.id, order.totalAmount)}
                            className="text-blue-600 hover:text-blue-800 transition-colors flex items-center gap-1"
                            title="Thanh toán lại"
                          >
                            <CreditCard className="w-4 h-4" />
                            <span className="text-xs hidden sm:inline">Thanh toán</span>
                          </button>
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            {/* Pagination Component */}
            <div className="p-4 border-t border-gray-100">
              <Pagination
                currentPage={currentPage}
                totalPages={totalPages}
                totalElements={totalElements}
                limit={pageSize}
                onChangePage={setCurrentPage}
              />
            </div>
          </div>
        )}
      </div>
      {/* Modal xác nhận thao tác đơn hàng */}
      <ConfirmModal {...confirmDialogProps} />
    </section>
  );
}
