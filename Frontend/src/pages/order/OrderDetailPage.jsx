import { useEffect, useState } from 'react';
import { useParams, Link } from 'react-router-dom';
import { CheckCircle, MapPin, Package, Clock, CreditCard, Copy } from 'lucide-react';
import OrderService from '../../services/OrderService';
import Button from '../../components/ui/Button';
import LoadingSpinner from '../../components/ui/LoadingSpinner';
import toast from 'react-hot-toast';

export default function OrderDetailPage() {
  const { id } = useParams(); //lấy id
  const [order, setOrder] = useState(null);
  const [isLoading, setIsLoading] = useState(true);

  //fetch theo id
  useEffect(() => {
    const fetchOrder = async () => {
      try {
        setIsLoading(true);
        //theo id đơn hành
        const response = await OrderService.getById(id);
        const data = response.data;
        if (data) {
          setOrder(data);
        }
      } catch (error) {
        console.error("Lỗi tải chi tiết đơn hàng:", error);
        toast.error("Không thể tải thông tin đơn hàng.");
      } finally {
        setIsLoading(false);
      }
    };

    if (id) {
      fetchOrder();
    }
  }, [id]);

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
        return <span className="bg-yellow-100 text-yellow-800 text-xs font-medium px-2.5 py-0.5 rounded-luxury border border-yellow-300">Chờ xử lý</span>;
      case 'PROCESSING':
        return <span className="bg-blue-100 text-blue-800 text-xs font-medium px-2.5 py-0.5 rounded-luxury border border-blue-300">Đang xử lý</span>;
      case 'SHIPPED':
        return <span className="bg-indigo-100 text-indigo-800 text-xs font-medium px-2.5 py-0.5 rounded-luxury border border-indigo-300">Đang giao hàng</span>;
      case 'DELIVERED':
        return <span className="bg-green-100 text-green-800 text-xs font-medium px-2.5 py-0.5 rounded-luxury border border-green-300">Đã giao hàng</span>;
      case 'CANCELLED':
        return <span className="bg-red-100 text-red-800 text-xs font-medium px-2.5 py-0.5 rounded-luxury border border-red-300">Đã huỷ</span>;
      case 'PAYMENT_FAILED':
        return <span className="bg-red-100 text-red-800 text-xs font-medium px-2.5 py-0.5 rounded-luxury border border-red-300">Thanh toán lỗi</span>;
      case 'RETURNED':
        return <span className="bg-amber-100 text-amber-800 text-xs font-medium px-2.5 py-0.5 rounded-luxury border border-amber-300">Đang hoàn về cửa hàng</span>;
      case 'RESTOCKED':
        return <span className="bg-slate-100 text-slate-700 text-xs font-medium px-2.5 py-0.5 rounded-luxury border border-slate-300">Đã hoàn về cửa hàng</span>;
      default:
        return <span className="bg-gray-100 text-gray-800 text-xs font-medium px-2.5 py-0.5 rounded-luxury border border-gray-300">{status}</span>;
    }
  };

  if (isLoading) {
    return (
      <div className="min-h-[60vh] flex items-center justify-center bg-slate-50">
        <LoadingSpinner />
      </div>
    );
  }

  if (!order) {
    return (
      <div className="min-h-[60vh] flex flex-col items-center justify-center bg-slate-50">
        <Package className="w-16 h-16 text-gray-300 mb-4" />
        <h2 className="text-2xl  text-primary mb-2">Không tìm thấy đơn hàng</h2>
        <Link to="/">
          <Button variant="primary">Trở về Trang chủ</Button>
        </Link>
      </div>
    );
  }

  return (
    <section className="bg-slate-50 py-8 antialiased md:py-16 min-h-screen">
      <div className="mx-auto max-w-4xl px-4 2xl:px-0">

        {/* Header hoá đơn */}
        <div className="mb-6 flex flex-col sm:flex-row items-center justify-between gap-4 bg-white p-6 rounded-luxury shadow-card border border-gray-100">
          <div className="flex items-center gap-4">
            <div className="w-12 h-12 bg-green-50 rounded-full flex items-center justify-center">
              <CheckCircle className="w-6 h-6 text-green-500" />
            </div>
            <div>
              <h2 className="text-xl  font-bold text-primary">Cảm ơn bạn đã đặt hàng!</h2>
              <p className="text-sm font-sans text-gray-500">
                Đơn hàng <span className="font-semibold text-gray-900">#{order.id.split('-')[0].toUpperCase()}</span> đã được ghi nhận.
              </p>
            </div>
          </div>
          <div className="text-right">
            {getStatusBadge(order.status)}
            <p className="text-xs text-gray-500 mt-2 flex items-center justify-end gap-1">
              <Clock className="w-3 h-3" />
              {formatDate(order.createdAt)}
            </p>
          </div>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-3 gap-6">

          {/* Main Info (Left) */}
          <div className="md:col-span-2 space-y-6">

            {/* Products List */}
            <div className="bg-white p-6 rounded-luxury shadow-card border border-gray-100">
              <h3 className="text-lg  font-semibold text-primary mb-4 border-b border-gray-100 pb-3 flex items-center gap-2">
                <Package className="w-5 h-5 text-gray-400" />
                Chi tiết sản phẩm
              </h3>

              <div className="space-y-4">
                {order.details && order.details.map((item, index) => (
                  <div key={item.id || index} className="flex flex-col sm:flex-row justify-between gap-4 py-2 border-b border-gray-50 last:border-0">
                    <div className="flex-1">
                      <p className="font-semibold  text-primary text-base">{item.variant?.product?.name}</p>
                      <p className="text-xs font-sans text-gray-500 mt-1">SKU: {item.variant?.sku}</p>
                    </div>
                    <div className="flex sm:flex-col justify-between sm:justify-center items-center sm:items-end gap-2 sm:gap-1 w-full sm:w-32">
                      <span className="text-sm font-medium text-gray-900">{formatPrice(item.priceAtPurchase)}</span>
                      <span className="text-xs text-gray-500">x {item.quantity}</span>
                    </div>
                  </div>
                ))}
              </div>
            </div>

            {/* Total summary */}
            <div className="bg-white p-6 rounded-luxury shadow-card border border-gray-100 flex flex-col items-end">
              <dl className="flex items-center justify-between gap-4 w-full sm:w-1/2 py-2">
                <dt className="text-sm font-normal text-gray-500">Tạm tính</dt>
                <dd className="text-sm font-medium text-gray-900">
                  {formatPrice(order.details?.reduce((sum, item) => sum + (item.priceAtPurchase * item.quantity), 0) || 0)}
                </dd>
              </dl>
              <dl className="flex items-center justify-between gap-4 w-full sm:w-1/2 py-2">
                <dt className="text-sm font-normal text-gray-500">Phí vận chuyển</dt>
                <dd className={`text-sm font-medium ${((order.totalAmount || 0) - (order.details?.reduce((sum, item) => sum + (item.priceAtPurchase * item.quantity), 0) || 0)) > 0 ? 'text-gray-900' : 'text-green-600'}`}>
                  {((order.totalAmount || 0) - (order.details?.reduce((sum, item) => sum + (item.priceAtPurchase * item.quantity), 0) || 0)) > 0
                    ? formatPrice((order.totalAmount || 0) - (order.details?.reduce((sum, item) => sum + (item.priceAtPurchase * item.quantity), 0) || 0))
                    : 'Miễn phí'}
                </dd>
              </dl>
              <dl className="flex items-center justify-between gap-4 w-full sm:w-1/2 py-3 border-t border-gray-100 mt-2">
                <dt className="text-base font-bold text-primary">Tổng cộng</dt>
                <dd className="text-lg font-bold text-danger">{formatPrice(order.totalAmount)}</dd>
              </dl>
            </div>

          </div>

          {/* Sidebar Info (Right) */}
          <div className="space-y-6">

            {/* Customer & Shipping Info */}
            <div className="bg-white p-6 rounded-luxury shadow-card border border-gray-100">
              <h3 className="text-base  font-semibold text-primary mb-4 flex items-center gap-2">
                <MapPin className="w-5 h-5 text-gray-400" />
                Thông tin nhận hàng
              </h3>

              <div className="space-y-3 font-sans text-sm">
                <div>
                  <p className="text-gray-500 text-xs">Mã đơn hàng</p>
                  <div className="flex items-start justify-between gap-2 mt-0.5">
                    <p className="font-medium text-gray-900 break-all">{order.id}</p>
                    <button
                      onClick={() => {
                        navigator.clipboard.writeText(order.id);
                        toast.success('Đã sao chép mã đơn hàng');
                      }}
                      className="text-gray-400 hover:text-primary transition-colors shrink-0 mt-0.5"
                      title="Sao chép mã"
                    >
                      <Copy size={14} />
                    </button>
                  </div>
                </div>
                <div>
                  <p className="text-gray-500 text-xs">Người nhận</p>
                  <p className="font-medium text-gray-900">{order.user?.fullName || order.userName || "Khách hàng"}</p>
                </div>
                <div>
                  <p className="text-gray-500 text-xs">Địa chỉ giao hàng</p>
                  <p className="font-medium text-gray-900">{order.shippingAddress || "N/A"}</p>
                </div>
              </div>
            </div>

            {/* Payment Method */}
            <div className="bg-white p-6 rounded-luxury shadow-card border border-gray-100">
              <h3 className="text-base  font-semibold text-primary mb-4 flex items-center gap-2">
                <CreditCard className="w-5 h-5 text-gray-400" />
                Thanh toán
              </h3>

              <div className="font-sans text-sm">
                <p className="font-medium text-gray-900">{order.paymentMethod?.name || order.paymentMethod?.id}</p>
                {order.paymentMethod?.id === 'pay-uuid-cod' && (
                  <p className="text-xs text-gray-500 mt-1">Thanh toán bằng tiền mặt khi nhận hàng.</p>
                )}
              </div>
            </div>

          </div>

        </div>

        <div className="mt-8 text-center">
          <Link to="/">
            <Button variant="outline">Tiếp tục mua sắm</Button>
          </Link>
        </div>

      </div>
    </section>
  );
}
