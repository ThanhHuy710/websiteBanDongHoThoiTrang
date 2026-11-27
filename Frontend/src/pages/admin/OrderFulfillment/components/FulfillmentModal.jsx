import { useState, useEffect } from 'react';
import { X } from 'lucide-react';
import Button from '../../../../components/ui/Button';
import VariantSerialSelector from './VariantSerialSelector';

//nhân viên duyệt đơn hàng, chọn serial cho từng sản phẩm trong đơn hàng, xác nhận xuất kho
export default function FulfillmentModal({ isOpen, onClose, order, userBranchId, onSubmit, isSubmitting }) {
  const [selections, setSelections] = useState({});

  useEffect(() => {
    if (isOpen) {
      // eslint-disable-next-line react-hooks/set-state-in-effect
      setSelections({});
    }
  }, [isOpen]);

  if (!isOpen || !order) return null;

  const handleSelectionChange = (variantId, serials) => {
    setSelections(prev => ({
      ...prev,
      [variantId]: serials
    }));
  };

  // Kiểm tra số serial cần chọn của toàn bộ biến thể.
  const isFormValid = order.details?.every(detail => {
    const selectedCount = selections[detail.variant?.id]?.length || 0;
    return selectedCount === detail.quantity;
  });

  // VALIDATE FORM: Kiểm tra số lượng serial đã chọn trước khi duyệt xuất kho.
  const handleSubmit = () => {
    if (!isFormValid) return;

    // Flatten selections into a single array
    const serialCodes = Object.values(selections).flat();
    onSubmit(serialCodes);
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 transition-all duration-300">
      <div className="absolute inset-0 bg-slate-900/40 backdrop-blur-sm" onClick={() => !isSubmitting && onClose()}></div>
      <div className="bg-white rounded-2xl shadow-xl w-full max-w-3xl max-h-[90vh] flex flex-col relative">
        <div className="flex justify-between items-center p-6 border-b border-gray-100 shrink-0">
          <div>
            <h3 className="text-xl font-bold text-primary">Xác nhận đơn hàng</h3>
            <p className="text-sm text-gray-500 font-sans mt-1 flex gap-1">
              Đơn hàng: <strong className="text-gray-800 break-all">{order.id}</strong>
            </p>
            <p className="text-sm text-gray-500 font-sans mt-1">
              Khách hàng: <strong className="text-gray-800">{order.customerName || order.user?.fullName}</strong>
            </p>
          </div>
          <button onClick={() => !isSubmitting && onClose()} className="text-gray-400 hover:text-gray-600 transition-colors p-1">
            <X size={20} />
          </button>
        </div>

        <div className="p-6 overflow-y-auto flex-1 font-sans">
          {!userBranchId ? (
            <div className="p-4 bg-red-50 text-red-700 rounded-lg border border-red-200">
              Bạn không thuộc chi nhánh nào nên không thể duyệt xuất kho. Vui lòng liên hệ Admin hệ thống.
            </div>
          ) : (
            <div className="space-y-2">
              <p className="text-sm text-gray-600 mb-4">
                Tổng số sản phẩm cần xuất kho: <strong className="text-primary">{order.details?.reduce((sum, item) => sum + item.quantity, 0) || 0}</strong>
              </p>

              {order.details?.map(detail => (
                <VariantSerialSelector
                  key={detail.id}
                  detail={detail}
                  branchId={userBranchId}
                  onSelectionChange={handleSelectionChange}
                />
              ))}
            </div>
          )}
        </div>

        <div className="p-6 border-t border-gray-100 flex justify-end gap-3 shrink-0">
          <Button type="button" variant="outline" onClick={() => !isSubmitting && onClose()}>Hủy</Button>
          <Button
            type="button"
            onClick={handleSubmit}
            disabled={!isFormValid || !userBranchId || isSubmitting}
            isLoading={isSubmitting}
          >
            Xác nhận & Xuất kho
          </Button>
        </div>
      </div>
    </div>
  );
}
