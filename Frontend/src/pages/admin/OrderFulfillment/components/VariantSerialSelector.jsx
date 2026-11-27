import { useState, useEffect } from 'react';
import OrderService from '../../../../services/OrderService';
import { toast } from 'react-hot-toast';

export default function VariantSerialSelector({ detail, branchId, onSelectionChange }) {
  const [availableSerials, setAvailableSerials] = useState([]);
  const [selectedSerials, setSelectedSerials] = useState(Array(detail.quantity).fill(''));
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    const fetchSerials = async () => {
      try {
        setLoading(true);
        // Pass "default" or empty if branchId is not available
        const safeBranchId = branchId || "default";
        const res = await OrderService.getAvailableSerials(safeBranchId, detail.variant?.id);
        setAvailableSerials(res?.data || []);
      } catch (error) {
        console.error("Lỗi lấy serial:", error);
        toast.error("Không thể tải Serial khả dụng của " + detail.variant?.product?.name);
      } finally {
        setLoading(false);
      }
    };
    fetchSerials();
  }, [branchId, detail.variant?.id, detail.variant?.product?.name]);

  const handleSelectChange = (index, value) => {
    const newSelected = [...selectedSerials];
    newSelected[index] = value;
    setSelectedSerials(newSelected);
    // Remove empty strings when passing to parent
    onSelectionChange(detail.variant?.id, newSelected.filter(s => s !== ''));
  };

  const selectedCount = selectedSerials.filter(s => s !== '').length;
  const isSatisfied = selectedCount === detail.quantity;

  return (
    <div className="bg-slate-50 border border-gray-200 rounded-xl p-4 mb-4">
      <div className="flex justify-between items-center mb-3">
        <div>
          <h4 className="font-bold text-gray-800">{detail.variant?.product?.name}</h4>
          <p className="text-xs text-gray-500">SKU: {detail.variant?.sku}</p>
        </div>
        <div className={`px-3 py-1 rounded-full text-xs font-bold ${isSatisfied ? 'bg-green-100 text-green-700' : 'bg-amber-100 text-amber-700'}`}>
          Đã chọn: {selectedCount} / {detail.quantity}
        </div>
      </div>

      {loading ? (
        <div className="text-sm text-gray-500 py-2">Đang tải mã Serial...</div>
      ) : (
        <div className="space-y-3">
          {Array.from({ length: detail.quantity }).map((_, index) => (
            <div key={index} className="flex items-center gap-3">
              <span className="text-sm font-medium text-gray-600 min-w-[70px]">Mã #{index + 1}:</span>
              <select
                className="flex-1 border border-gray-300 rounded-lg p-2 text-sm focus:outline-none focus:border-primary focus:ring-1 focus:ring-primary bg-white"
                value={selectedSerials[index]}
                onChange={(e) => handleSelectChange(index, e.target.value)}
              >
                <option value="">-- Chọn mã Serial --</option>
                {availableSerials.map(serial => (
                  <option
                    key={serial}
                    value={serial}
                    disabled={selectedSerials.includes(serial) && selectedSerials[index] !== serial}
                  >
                    {serial}
                  </option>
                ))}
              </select>
            </div>
          ))}
          {availableSerials.length === 0 && (
            <div className="text-sm text-red-500 py-1">Chi nhánh này hiện không có sẵn mã Serial cho sản phẩm này.</div>
          )}
        </div>
      )}
    </div>
  );
}
