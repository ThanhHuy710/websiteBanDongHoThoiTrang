import { Eye, CheckCircle, XCircle, Truck, Loader2, Search, Filter, Copy } from 'lucide-react';
import LoadingSpinner from '../../../components/ui/LoadingSpinner';
import toast from 'react-hot-toast';
import Badge from '../../../components/ui/Badge';
import Modal from '../../../components/ui/Modal';
import Button from '../../../components/ui/Button';
import FulfillmentModal from './components/FulfillmentModal';
import OrderFilterSidebar from './components/OrderFilterSidebar';
import Pagination from '../../../components/ui/Pagination';
import ConfirmModal from '../../../components/ui/ConfirmModal';
import ReasonModal from '../../../components/ui/ReasonModal';
import useOrderManagement from './hooks/useOrderManagement';

export default function OrderList() {
  // Lấy dữ liệu và handler từ hook quản lý đơn hàng.
  const {
    user, orders, loading, submittingId, page, setPage, limit, setLimit, totalPages, totalElements,
    filters, isFilterOpen, setIsFilterOpen, isModalOpen, setIsModalOpen, selectedOrder,
    isFulfillModalOpen, setIsFulfillModalOpen, orderToFulfill, isSubmitting,
    handleFilterChange, clearFilters, handleSearch, handleCancelOrder, handleUpdateStatus,
    handleFulfillSubmit, handleMarkReturned, openDetailModal, confirmDialogProps, reasonDialogProps,
  } = useOrderManagement();

  const getStatusBadge = (status) => {
    switch (status) {
      case 'PENDING': return <Badge variant="warning">Chờ xác nhận</Badge>;
      case 'PAID': return <Badge className="bg-emerald-100 text-emerald-800">Đã thanh toán</Badge>;
      case 'PAYMENT_FAILED': return <Badge variant="danger">Thanh toán thất bại</Badge>;
      case 'PROCESSING': return <Badge className="bg-blue-100 text-blue-800">Đang xử lý</Badge>;
      case 'SHIPPED': return <Badge className="bg-indigo-100 text-indigo-800">Đang giao hàng</Badge>;
      case 'DELIVERED': return <Badge variant="success">Đã giao</Badge>;
      case 'RETURNED': return <Badge className="bg-red-100 text-red-800">Hàng hoàn</Badge>;
      case 'RESTOCKED': return <Badge className="bg-slate-100 text-slate-700">Đã nhập kho hoàn</Badge>;
      case 'CANCELLED': return <Badge variant="danger">Đã hủy</Badge>;
      default: return <Badge>{status}</Badge>;
    }
  };

  const getActionButton = (order) => {
    if (order.status === 'PENDING' || order.status === 'PAID') {
      return (
        <button
          onClick={() => handleUpdateStatus(order.id, order.status)}
          className="inline-flex items-center gap-1.5 px-3 py-1.5 bg-primary text-white hover:bg-opacity-90 rounded-luxury text-xs font-medium transition-colors"
          title="Duyệt đơn hàng"
        >
          <CheckCircle size={14} /> Duyệt đơn
        </button>
      );
    }
    if (order.status === 'PROCESSING') {
      return (
        <button
          onClick={() => handleUpdateStatus(order.id, 'PROCESSING')}
          disabled={submittingId === order.id}
          className="inline-flex items-center gap-1.5 px-3 py-1.5 bg-green-600 text-white hover:bg-opacity-90 rounded-luxury text-xs font-medium transition-colors disabled:opacity-50"
          title="Hoàn thành"
        >
          {submittingId === order.id ? <Loader2 size={14} className="animate-spin" /> : <CheckCircle size={14} />}
          Hoàn thành
        </button>
      );
    }
    return null;
  };

  return (
    <div className="relative flex h-full min-h-0 flex-col space-y-4 overflow-hidden text-sm">
      {/* Header & Search */}
      <div className="shrink-0 bg-white rounded-xl shadow-sm p-4 border border-gray-100">
        <div className="flex flex-col xl:flex-row items-center justify-between gap-4">
          <div className="flex items-center gap-3 w-full xl:w-1/4">
            <div>
              <h2 className="text-xl font-bold text-primary">
                Duyệt Đơn Hàng {user?.branch?.name ? `- ${user.branch.name}` : ''}
              </h2>
              <p className="text-sm text-gray-500 font-sans">Duyệt đơn và cập nhật trạng thái</p>
            </div>
          </div>

          <form onSubmit={handleSearch} className="flex flex-1 flex-col md:flex-row gap-4 w-full xl:w-3/4 items-center justify-between">
            <div className="flex justify-center flex-1 w-full">
              <div className="relative w-full max-w-md">
                <Search className="absolute left-4 top-1/2 -translate-y-1/2 text-slate-400" size={18} />
                <input
                  type="text"
                  placeholder="Tìm theo tên khách hàng..."
                  value={filters.keyword}
                  onChange={(e) => handleFilterChange('keyword', e.target.value)}
                  className="w-full pl-11 pr-4 py-2.5 border-2 border-slate-300 bg-slate-50 rounded-full focus:outline-none focus:ring-4 focus:ring-primary/10 focus:border-primary focus:bg-white transition-all text-sm font-medium text-slate-700"
                />
              </div>
            </div>

            <div className="flex flex-wrap md:flex-nowrap gap-3 shrink-0 w-full md:w-auto justify-end">
              <button
                type="button"
                onClick={() => setIsFilterOpen(true)}
                className="flex items-center gap-2 px-5 py-2.5 border-2 border-slate-300 text-slate-700 bg-slate-50 rounded-lg hover:bg-slate-100 hover:border-slate-400 transition-all font-semibold text-sm outline-none shadow-sm"
              >
                <Filter size={18} />
                Bộ lọc Nâng Cao
              </button>
            </div>
          </form>
        </div>
      </div>

      <div className="flex-1 bg-white rounded-xl shadow-sm border border-slate-200 flex flex-col overflow-hidden relative">
        {loading ? (
          <div className="flex-1 flex justify-center items-center py-20">
            <LoadingSpinner />
          </div>
        ) : (
          <div className="min-h-0 flex-1 overflow-auto rounded-xl border border-gray-100">
            <table className="w-full text-left border-collapse min-w-[800px]">
              <thead className="sticky top-0 z-10 bg-slate-50 text-sm text-gray-600 font-sans border-b border-gray-200">
                <tr>
                  <th className="py-4 px-5 font-semibold whitespace-nowrap">Mã Đơn</th>
                  <th className="py-4 px-5 font-semibold whitespace-nowrap">Khách hàng</th>
                  <th className="py-4 px-5 font-semibold whitespace-nowrap">Ngày đặt</th>
                  <th className="py-4 px-5 font-semibold whitespace-nowrap">Tổng tiền</th>
                  <th className="py-4 px-5 font-semibold whitespace-nowrap">Trạng thái</th>
                  <th className="py-4 px-5 font-semibold text-right whitespace-nowrap">Thao tác</th>
                </tr>
              </thead>
              <tbody className="text-sm font-sans divide-y divide-gray-100">
                {orders.length === 0 ? (
                  <tr>
                    <td colSpan="6" className="py-16 text-center text-gray-400">
                      Không có đơn hàng nào cần xử lý
                    </td>
                  </tr>
                ) : orders.map((order) => (
                  <tr key={order.id} className="hover:bg-slate-50/80 transition-colors">
                    <td className="py-3 px-5 font-medium text-gray-800 text-xs whitespace-nowrap">#{order.id.substring(0, 8).toUpperCase()}</td>
                    <td className="py-3 px-5 text-gray-600 whitespace-nowrap">{order.user?.fullName || order.userName || 'Khách lẻ'}</td>
                    <td className="py-3 px-5 text-gray-600 whitespace-nowrap">{new Date(order.createdAt).toLocaleDateString('vi-VN')}</td>
                    <td className="py-3 px-5 font-bold text-danger whitespace-nowrap">
                      {order.totalAmount?.toLocaleString('vi-VN')} đ
                    </td>
                    <td className="py-3 px-5 whitespace-nowrap">{getStatusBadge(order.status || 'PENDING')}</td>
                    <td className="py-3 px-5 text-right whitespace-nowrap">
                      <div className="flex items-center justify-end gap-2">
                        <button
                          onClick={() => openDetailModal(order)}
                          className="p-1.5 bg-blue-50 text-blue-600 hover:bg-blue-100 rounded-lg transition-colors"
                          title="Xem chi tiết"
                        >
                          <Eye size={18} />
                        </button>

                        {getActionButton(order)}

                        {order.status === 'PENDING' && (
                          <button
                            onClick={() => handleCancelOrder(order.id)}
                            className="inline-flex items-center gap-1.5 px-3 py-1.5 bg-white border border-red-200 text-red-600 hover:bg-red-50 rounded-lg text-xs font-medium transition-colors"
                            title="Từ chối đơn"
                          >
                            <XCircle size={14} /> Từ chối
                          </button>
                        )}

                        {order.status === 'SHIPPED' && (
                          <button
                            onClick={() => handleMarkReturned(order.id)}
                            disabled={submittingId === order.id}
                            className="inline-flex items-center gap-1.5 rounded-lg border border-red-200 bg-white px-3 py-1.5 text-xs font-medium text-red-600 transition-colors hover:bg-red-50 disabled:opacity-50"
                            title="Giao thất bại / khách không nhận"
                          >
                            {submittingId === order.id ? <Loader2 size={14} className="animate-spin" /> : <Truck size={14} />}
                            Giao thất bại
                          </button>
                        )}
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}

        <div className="shrink-0 border-t border-slate-200 bg-white p-4 [&>div]:mt-0">
          <Pagination
            currentPage={page}
            totalPages={totalPages}
            totalElements={totalElements}
            limit={limit}
            onChangePage={setPage}
            onChangeLimit={setLimit}
          />
        </div>
      </div>

      <Modal
        isOpen={isModalOpen}
        onClose={() => setIsModalOpen(false)}
        title="Chi tiết đơn hàng"
      >
        {selectedOrder && (
          <div className="py-2">
            <div className="mb-4 space-y-2 text-sm text-gray-700">
              <div className="flex items-center gap-2">
                <strong>Mã đơn hàng:</strong> 
                <span className="break-all">{selectedOrder.id}</span>
                <button 
                  onClick={() => {
                    navigator.clipboard.writeText(selectedOrder.id);
                    toast.success('Đã sao chép mã đơn hàng');
                  }}
                  className="p-1 text-gray-400 hover:text-primary transition-colors"
                  title="Sao chép mã"
                >
                  <Copy size={14} />
                </button>
              </div>
              <p><strong>Khách hàng:</strong> {selectedOrder.customerName || selectedOrder.user?.fullName}</p>
              <p><strong>Địa chỉ:</strong> {selectedOrder.shippingAddress || 'N/A'}</p>
              <p><strong>Trạng thái:</strong> {selectedOrder.status}</p>
            </div>

            <h4 className="font-bold  text-primary mb-2">Danh sách sản phẩm:</h4>
            <div className="border border-gray-100 rounded-luxury overflow-hidden">
              <table className="w-full text-sm">
                <thead className="bg-slate-50">
                  <tr>
                    <th className="py-2 px-3 text-left">Sản phẩm</th>
                    <th className="py-2 px-3 text-center">SL</th>
                    <th className="py-2 px-3 text-right">Giá</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-gray-100">
                  {selectedOrder.details?.map((detail, idx) => (
                    <tr key={idx}>
                      <td className="py-2 px-3">
                        {detail.variant?.product?.name || 'Sản phẩm'}
                        <div className="text-xs text-gray-400 mt-1">SKU: {detail.variant?.sku}</div>
                      </td>
                      <td className="py-2 px-3 text-center">{detail.quantity}</td>
                      <td className="py-2 px-3 text-right text-danger font-bold">
                        {detail.priceAtPurchase?.toLocaleString('vi-VN')} đ
                      </td>
                    </tr>
                  )) || (
                      <tr><td colSpan="3" className="py-4 text-center">Không có chi tiết</td></tr>
                    )}
                </tbody>
              </table>
            </div>
            <div className="mt-4 flex justify-end">
              <Button onClick={() => setIsModalOpen(false)}>Đóng</Button>
            </div>
          </div>
        )}
      </Modal>

      <OrderFilterSidebar
        filters={filters}
        handleFilterChange={handleFilterChange}
        isOpen={isFilterOpen}
        onClose={() => setIsFilterOpen(false)}
        clearFilters={clearFilters}
      />

      <FulfillmentModal
        isOpen={isFulfillModalOpen}
        onClose={() => setIsFulfillModalOpen(false)}
        order={orderToFulfill}
        userBranchId={user?.branch?.id}
        isSubmitting={isSubmitting}
        onSubmit={handleFulfillSubmit}
      />

      {/* Modal xác nhận và nhập lý do cho thao tác đơn hàng */}
      <ConfirmModal {...confirmDialogProps} />
      <ReasonModal {...reasonDialogProps} />
    </div>
  );
}
