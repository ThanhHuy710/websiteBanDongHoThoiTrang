import { useState } from 'react';
import { Search, Package, ArrowRight, Loader2 } from 'lucide-react';
import { toast } from 'react-hot-toast';
import InventoryTransferService from '../../../services/InventoryTransferService';
import CreateTransferModal from './CreateTransferModal';

const formatCurrency = (value) =>
  new Intl.NumberFormat('vi-VN', {
    style: 'currency',
    currency: 'VND',
    maximumFractionDigits: 0,
  }).format(value);

const TransferDashboard = () => {
  const [sku, setSku] = useState('');
  const [stockList, setStockList] = useState([]);
  const [loading, setLoading] = useState(false);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [selectedBranch, setSelectedBranch] = useState(null);

  const handleCheckStock = async (e) => {
    e.preventDefault();
    // VALIDATE FORM: Kiểm tra SKU trước khi tra cứu tồn kho luân chuyển.
    if (!sku.trim()) {
      toast.error('Vui lòng nhập mã SKU sản phẩm');
      return;
    }

    setLoading(true);
    try {
      const res = await InventoryTransferService.checkStockBySku(sku.trim());
      const data = res?.data || [];
      setStockList(data);
      if (data.length === 0) {
        toast.error('Không tìm thấy tồn kho cho mã này');
      }
    } catch (error) {
      console.error('Lỗi kiểm tra tồn kho:', error);
      toast.error('Lỗi khi kiểm tra tồn kho');
      setStockList([]);
    } finally {
      setLoading(false);
    }
  };

  const openCreateModal = (branch) => {
    setSelectedBranch(branch);
    setIsModalOpen(true);
  };

  return (
    <div className="flex flex-col h-[calc(100vh-2rem)] space-y-4 relative overflow-hidden text-sm">
      {/* Header & Search */}
      <div className="shrink-0 bg-white rounded-xl shadow-sm p-4 border border-gray-100">
        <div className="grid items-center gap-4 xl:grid-cols-[minmax(0,1fr)_minmax(320px,32rem)_minmax(0,1fr)]">
          <div className="flex w-full items-center gap-3">
            <div className="w-10 h-10 bg-gold/10 text-gold rounded-xl flex items-center justify-center shrink-0">
              <Package size={20} strokeWidth={2.5} />
            </div>
            <div>
              <h2 className="text-xl font-bold text-primary">Kiểm tra Tồn kho & Xin hàng</h2>
              <p className="text-sm text-gray-500 font-sans">Tìm kiếm và yêu cầu luân chuyển sản phẩm</p>
            </div>
          </div>

          <form onSubmit={handleCheckStock} className="contents">
            <div className="relative w-full xl:col-start-2">
              <Search className="absolute left-4 top-1/2 -translate-y-1/2 text-slate-400" size={18} />
              <input
                type="text"
                placeholder="Nhập mã SKU (vd: WATCH-001)..."
                value={sku}
                onChange={(e) => setSku(e.target.value)}
                className="w-full pl-11 pr-4 py-2.5 border-2 border-slate-300 bg-slate-50 rounded-full focus:outline-none focus:ring-4 focus:ring-primary/10 focus:border-primary focus:bg-white transition-all text-sm font-medium text-slate-700"
              />
            </div>
            <button
              type="submit"
              disabled={loading}
              className="flex items-center justify-center gap-2 px-6 py-2.5 bg-primary text-white font-semibold rounded-lg hover:bg-slate-800 transition-all shadow-sm disabled:opacity-50 xl:col-start-3 xl:justify-self-end"
            >
              {loading ? <Loader2 size={18} className="animate-spin" /> : <Search size={18} />}
              Kiểm tra
            </button>
          </form>
        </div>
      </div>

      {/* Content */}
      <div className="flex-1 bg-white rounded-xl shadow-sm border border-slate-200 flex flex-col overflow-hidden relative">
        {stockList.length > 0 ? (
          <div className="flex-1 overflow-auto">
            <table className="w-full min-w-[1000px] text-left">
              <thead className="sticky top-0 bg-slate-50 text-sm text-gray-600 font-sans border-b border-gray-200 z-10">
                <tr>
                  <th className="px-6 py-4 font-semibold uppercase tracking-wider">Chi nhánh (Kho)</th>
                  <th className="px-6 py-4 font-semibold uppercase tracking-wider text-center">Số lượng tồn</th>
                  <th className="px-6 py-4 font-semibold uppercase tracking-wider text-center">Giao hàng dự kiến</th>
                  <th className="px-6 py-4 font-semibold uppercase tracking-wider text-center">Phí vận chuyển</th>
                  <th className="px-6 py-4 font-semibold uppercase tracking-wider text-right">Thao tác</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-gray-100 font-sans text-sm">
                {stockList.map((branch) => (
                  <tr key={branch.branchId} className="hover:bg-slate-50/80 transition-colors">
                    <td className="px-6 py-4">
                      <div className="font-bold text-primary">{branch.branchName}</div>
                      <div className="text-xs text-gray-500 mt-1">ID: {branch.branchId}</div>
                      {branch.distance != null && (
                        <div className="mt-1 text-xs text-gray-500">
                          Khoảng cách: {branch.distance.toFixed(1)} km
                        </div>
                      )}
                    </td>
                    <td className="px-6 py-4">
                      <div className="flex items-center justify-center text-primary font-bold">
                        <Package size={16} className="mr-2 text-gold" />
                        {branch.stockQuantity} sản phẩm
                      </div>
                    </td>
                    <td className="px-6 py-4">
                      <div className="flex items-center justify-center text-primary">
                        {branch.leadTime && branch.leadTime < 2000000000 ? (
                          new Date(branch.leadTime * 1000).toLocaleDateString('vi-VN')
                        ) : (
                          <span className="text-gray-400">Không xác định</span>
                        )}
                      </div>
                    </td>
                    <td className="px-6 py-4 text-center font-semibold text-primary">
                      {branch.shippingFee != null ? (
                        formatCurrency(branch.shippingFee)
                      ) : (
                        <span className="font-normal text-gray-400">Không xác định</span>
                      )}
                    </td>
                    <td className="px-6 py-4 text-right">
                      <button
                        onClick={() => openCreateModal(branch)}
                        disabled={branch.stockQuantity <= 0}
                        className="inline-flex items-center gap-2 px-4 py-2 border-2 border-primary text-primary hover:bg-primary hover:text-white rounded-lg text-sm font-semibold transition-colors disabled:opacity-50 disabled:cursor-not-allowed"
                      >
                        <ArrowRight size={16} />
                        Tạo phiếu xin hàng
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        ) : (
          <div className="flex-1 flex flex-col items-center justify-center text-gray-400 py-16">
            <Package size={64} strokeWidth={1} className="mb-4 text-gray-300" />
            <p className="text-base font-medium">Nhập SKU để tìm kiếm các chi nhánh có sẵn hàng</p>
          </div>
        )}
      </div>

      {isModalOpen && selectedBranch && (
        <CreateTransferModal
          sku={sku}
          fromWarehouse={selectedBranch}
          onClose={() => setIsModalOpen(false)}
          onSuccess={() => {
            setIsModalOpen(false);
            handleCheckStock({ preventDefault: () => { } });
          }}
        />
      )}
    </div>
  );
};

export default TransferDashboard;
