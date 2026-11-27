import { useState, useEffect } from 'react';
import { ArrowLeft } from 'lucide-react';
import { toast } from 'react-hot-toast';
import ImportTicketService from '../../../../services/ImportTicketService';

const ImportTicketDetail = ({ ticketId, onBack }) => {
  const [ticket, setTicket] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchDetail = async () => {
      try {
        setLoading(true);
        const res = await ImportTicketService.getById(ticketId);
        const data = res?.data?.data || res?.data;
        setTicket(data);

      } catch {
        toast.error('Lỗi khi tải chi tiết phiếu nhập');
        onBack();
      } finally {
        setLoading(false);
      }
    };
    if (ticketId) {
      fetchDetail();
    }
  }, [ticketId, onBack]);

  const formatCurrency = (amount) => {
    return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(amount || 0);
  };

  const formatDate = (dateString) => {
    if (!dateString) return '---';
    return new Date(dateString).toLocaleString('vi-VN');
  };

  if (loading) {
    return <div className="p-8 text-center">Đang tải dữ liệu chi tiết...</div>;
  }

  if (!ticket) return null;

  return (
    <div className="space-y-6">
      <div className="flex items-center gap-4">
        <button onClick={onBack} className="text-gray-500 hover:text-primary transition-colors">
          <ArrowLeft size={24} />
        </button>
        <h1 className="text-3xl font-bold text-primary">Chi Tiết Phiếu Nhập</h1>
      </div>

      <div className="bg-white rounded-luxury shadow-card p-6 space-y-8">
        <div>
          <h2 className="text-xl font-bold text-primary border-b pb-2 mb-4">1. Thông tin chung</h2>
          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            <div>
              <p className="text-sm font-medium text-gray-500">Mã phiếu nhập</p>
              <p className="text-gray-900 font-semibold">{ticket.id}</p>
            </div>
            <div>
              <p className="text-sm font-medium text-gray-500">Ngày lập</p>
              <p className="text-gray-900">{formatDate(ticket.importDate)}</p>
            </div>
            <div>
              <p className="text-sm font-medium text-gray-500">Người lập phiếu</p>
              <p className="text-gray-900">{ticket.admin?.fullName || ticket.admin?.username || ticket.admin?.id}</p>
            </div>
            <div>
              <p className="text-sm font-medium text-gray-500">Nhà cung cấp</p>
              <p className="text-gray-900">{ticket.supplier?.name || ticket.supplier?.id}</p>
            </div>
            <div>
              <p className="text-sm font-medium text-gray-500">Kho nhận hàng</p>
              <p className="text-gray-900">{ticket.receivingWarehouse?.name || ticket.receivingWarehouse?.id}</p>
            </div>
            <div className="md:col-span-2">
              <p className="text-sm font-medium text-gray-500">Ghi chú</p>
              <p className="text-gray-900">{ticket.note || 'Không có ghi chú'}</p>
            </div>
          </div>
        </div>

        <div>
          <h2 className="text-xl font-bold text-primary border-b pb-2 mb-4">2. Chi tiết mặt hàng</h2>
          <div className="overflow-x-auto">
            <table className="w-full text-left border-collapse">
              <thead>
                <tr className="bg-slate-50 border-b border-gray-200">
                  <th className="p-3 font-semibold text-primary">Sản phẩm</th>
                  <th className="p-3 font-semibold text-primary">Biến thể (Mã SKU)</th>
                  <th className="p-3 font-semibold text-primary text-right">Số lượng</th>
                  <th className="p-3 font-semibold text-primary text-right">Đơn giá nhập</th>
                  <th className="p-3 font-semibold text-primary text-right">Thành tiền</th>
                </tr>
              </thead>
              <tbody>
                {ticket.details && ticket.details.length > 0 ? (
                  ticket.details.map((detail, index) => (
                    <tr key={detail.id || index} className="border-b border-gray-100">
                      <td className="p-3 text-gray-900 font-medium">{detail.variant?.product?.name || 'Đang cập nhật'}</td>
                      <td className="p-3 text-gray-600">{detail.variant?.sku || detail.variant?.id}</td>
                      <td className="p-3 text-gray-900 text-right">{detail.quantity}</td>
                      <td className="p-3 text-gray-900 text-right">{formatCurrency(detail.unitPrice)}</td>
                      <td className="p-3 text-gray-900 text-right font-semibold">
                        {formatCurrency(detail.quantity * detail.unitPrice)}
                      </td>
                    </tr>
                  ))
                ) : (
                  <tr>
                    <td colSpan="5" className="p-6 text-center text-gray-500">Không có dữ liệu mặt hàng</td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>

          <div className="mt-6 flex justify-end items-center gap-4 p-4 bg-slate-50 rounded-lg">
            <span className="text-lg font-medium text-gray-700">Tổng tiền thanh toán:</span>
            <span className="text-2xl font-bold text-danger">
              {formatCurrency(ticket.totalAmount)}
            </span>
          </div>
        </div>
      </div>
    </div>
  );
};

export default ImportTicketDetail;
