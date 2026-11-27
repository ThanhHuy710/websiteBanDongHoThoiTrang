import { useCallback, useState, useEffect } from 'react';
import { X, Loader2 } from 'lucide-react';
import { toast } from 'react-hot-toast';
import InventoryTransferService from '../../../services/InventoryTransferService';

const CreateTransferModal = ({ sku, fromWarehouse, onClose, onSuccess }) => {
  const [availableSerials, setAvailableSerials] = useState([]);
  const [selectedSerials, setSelectedSerials] = useState([]);
  const [loadingSerials, setLoadingSerials] = useState(true);
  const [submitting, setSubmitting] = useState(false);

  const fetchSerials = useCallback(async () => {
    setLoadingSerials(true);
    try {
      const res = await InventoryTransferService.getAvailableSerials(
        sku,
        fromWarehouse.branchId,
      );
      setAvailableSerials(res?.data || []);
    } catch (error) {
      console.error('Lỗi tải danh sách Serial:', error);
      toast.error('Không thể tải danh sách Serial khả dụng');
    } finally {
      setLoadingSerials(false);
    }
  }, [fromWarehouse.branchId, sku]);

  useEffect(() => {
    // eslint-disable-next-line react-hooks/set-state-in-effect
    fetchSerials();
  }, [fetchSerials]);

  const handleToggleSerial = (serial) => {
    if (selectedSerials.includes(serial)) {
      setSelectedSerials(selectedSerials.filter(s => s !== serial));
    } else {
      setSelectedSerials([...selectedSerials, serial]);
    }
  };

  // VALIDATE FORM: Kiểm tra chi nhánh nhận và danh sách sản phẩm cần luân chuyển.
  const handleSubmit = async () => {
    if (selectedSerials.length === 0) {
      toast.error('Vui lòng chọn ít nhất 1 Serial để luân chuyển');
      return;
    }

    setSubmitting(true);
    try {
      await InventoryTransferService.createTransfer({
        sourceWarehouseId: fromWarehouse.branchId,
        serialIds: selectedSerials
      });
      toast.success('Tạo phiếu luân chuyển thành công!');
      onSuccess();
    } catch (error) {
      console.error('Lỗi tạo phiếu:', error);
      toast.error(error?.response?.data?.message || 'Lỗi khi tạo phiếu luân chuyển');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black bg-opacity-50 backdrop-blur-sm p-4">
      <div className="bg-white rounded-luxury shadow-xl w-full max-w-2xl max-h-[90vh] flex flex-col">
        {/* Header */}
        <div className="flex justify-between items-center p-6 border-b border-gray-100">
          <h3 className="text-xl  font-bold text-primary">
            Tạo Phiếu Xin Hàng
          </h3>
          <button onClick={onClose} className="text-gray-400 hover:text-danger transition-colors">
            <X size={24} />
          </button>
        </div>

        {/* Body */}
        <div className="p-6 overflow-y-auto flex-1 font-sans">
          <div className="mb-6 p-4 bg-slate-50 rounded-luxury border border-gray-100 text-sm">
            <p className="mb-2"><span className="text-gray-500">Từ kho (Gửi):</span> <strong className="text-primary">{fromWarehouse.branchName}</strong></p>
            <p className="mb-2"><span className="text-gray-500">Đến kho (Nhận):</span> <strong className="text-primary">Kho của bạn (Tự động điền)</strong></p>
            <p><span className="text-gray-500">Mã SKU:</span> <strong className="text-primary">{sku}</strong></p>
          </div>

          <div className="mb-4 flex justify-between items-end">
            <label className="block text-sm font-medium text-primary">
              Chọn danh sách Serial ({selectedSerials.length}/{availableSerials.length})
            </label>
            <button
              onClick={() => setSelectedSerials(availableSerials)}
              className="text-gold text-sm hover:underline"
            >
              Chọn tất cả
            </button>
          </div>

          {loadingSerials ? (
            <div className="flex justify-center py-8">
              <Loader2 className="animate-spin text-primary" size={24} />
            </div>
          ) : availableSerials.length === 0 ? (
            <div className="text-center py-8 text-gray-500">
              Kho này hiện không còn Serial nào khả dụng (IN_STOCK).
            </div>
          ) : (
            <div className="grid grid-cols-2 md:grid-cols-3 gap-3">
              {availableSerials.map((serial) => (
                <div
                  key={serial}
                  onClick={() => handleToggleSerial(serial)}
                  className={`cursor-pointer border rounded p-3 text-center text-sm font-medium transition-colors ${selectedSerials.includes(serial)
                      ? 'bg-primary border-primary text-white'
                      : 'bg-white border-gray-200 text-gray-700 hover:border-gold hover:text-gold'
                    }`}
                >
                  {serial}
                </div>
              ))}
            </div>
          )}
        </div>

        {/* Footer */}
        <div className="p-6 border-t border-gray-100 flex justify-end gap-3 bg-gray-50 rounded-b-luxury">
          <button
            onClick={onClose}
            className="px-5 py-2 text-sm font-medium text-gray-600 hover:bg-gray-200 rounded-luxury transition-colors"
          >
            Hủy bỏ
          </button>
          <button
            onClick={handleSubmit}
            disabled={submitting || selectedSerials.length === 0}
            className="px-5 py-2 text-sm font-medium bg-primary text-white rounded-luxury hover:bg-opacity-90 transition-colors flex items-center disabled:opacity-50"
          >
            {submitting ? <Loader2 size={16} className="animate-spin mr-2" /> : null}
            Xác nhận tạo phiếu
          </button>
        </div>
      </div>
    </div>
  );
};

export default CreateTransferModal;
