import Modal from '../../../../components/ui/Modal';
import Button from '../../../../components/ui/Button';
import { Box } from 'lucide-react';

//xem chi tiết sản phẩm
export default function ProductDetailModal({ isOpen, onClose, product, calculateDisplayPrice, calculateTotalStock }) {
  if (!product) return null;

  return (
    <Modal
      isOpen={isOpen}
      onClose={onClose}
      title="Chi tiết sản phẩm"
    >
      <div className="py-2 space-y-6 text-gray-700 font-sans max-h-[70vh] overflow-y-auto custom-scrollbar pr-2">

        {/* Header section */}
        <div className="flex gap-4 items-start pb-4 border-b border-gray-100">
          <div className="w-24 h-24 bg-gray-50 rounded-lg overflow-hidden border border-gray-200 shrink-0 flex items-center justify-center">
            {product.variants?.[0]?.imageUrl ? (
              <img
                src={product.variants[0].imageUrl}
                alt={product.name}
                className="w-full h-full object-cover mix-blend-multiply"
                onError={(e) => { e.target.onerror = null; e.target.src = '/watch.png'; }}
              />
            ) : (
              <Box className="w-8 h-8 text-gray-300" />
            )}
          </div>
          <div>
            <h3 className="text-xl  font-bold text-primary">{product.name}</h3>
            <p className="text-gray-500 font-medium">Thương hiệu: <span className="text-gray-800">{product.brand?.name || '--'}</span></p>
            <p className="text-danger font-bold text-lg mt-1">{calculateDisplayPrice(product.variants)}</p>
          </div>
        </div>

        {/* Specifications */}
        <div>
          <h4 className="font-bold text-gray-800 mb-3 uppercase text-sm">Thông số kỹ thuật</h4>
          <div className="grid grid-cols-2 gap-y-3 gap-x-4 text-sm">
            <div><span className="text-gray-500 block">Loại đồng hồ</span> <span className="font-medium">{product.watchType?.name || '--'}</span></div>
            <div><span className="text-gray-500 block">Bộ máy</span> <span className="font-medium">{product.movementType?.name || '--'}</span></div>
            <div><span className="text-gray-500 block">Kiểu dáng mặt</span> <span className="font-medium">{product.dialShape?.name || '--'}</span></div>
            <div><span className="text-gray-500 block">Chất liệu kính</span> <span className="font-medium">{product.glassMaterial?.name || '--'}</span></div>
            <div><span className="text-gray-500 block">Phong cách</span> <span className="font-medium">{product.style?.name || '--'}</span></div>
            <div><span className="text-gray-500 block">Đường kính mặt</span> <span className="font-medium">{product.dialSize || '--'}</span></div>
            <div><span className="text-gray-500 block">Kháng nước</span> <span className="font-medium">{product.waterResistance || '--'}</span></div>
            <div><span className="text-gray-500 block">Bảo hành</span> <span className="font-medium">{product.warrantyMonths} tháng</span></div>
          </div>
        </div>

        {/* Description */}
        {product.detailedDescription && (
          <div>
            <h4 className="font-bold text-gray-800 mb-2 uppercase text-sm">Mô tả chi tiết</h4>
            <div className="p-3 bg-gray-50 rounded-lg text-sm text-gray-700 whitespace-pre-wrap leading-relaxed border border-gray-100">
              {product.detailedDescription}
            </div>
          </div>
        )}

        {/* Variants */}
        <div>
          <div className="flex justify-between items-center mb-3">
            <h4 className="font-bold text-gray-800 uppercase text-sm">Danh sách Phiên bản</h4>
            <span className="text-xs bg-blue-50 text-blue-700 px-2 py-1 rounded-md font-bold">
              Tổng tồn: {calculateTotalStock(product.variants)}
            </span>
          </div>

          {product.variants?.length > 0 ? (
            <div className="overflow-x-auto border border-gray-200 rounded-lg">
              <table className="w-full text-left text-sm">
                <thead className="bg-gray-50 border-b border-gray-200 text-gray-600">
                  <tr>
                    <th className="py-2 px-3 font-semibold">SKU</th>
                    <th className="py-2 px-3 font-semibold">Màu sắc</th>
                    <th className="py-2 px-3 font-semibold text-right">Giá bán</th>
                    <th className="py-2 px-3 font-semibold text-center">Tồn kho</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-gray-100">
                  {product.variants.map((v, idx) => (
                    <tr key={idx} className="hover:bg-gray-50">
                      <td className="py-2 px-3 font-medium text-gray-800">{v.sku}</td>
                      <td className="py-2 px-3">{v.colorScheme}</td>
                      <td className="py-2 px-3 text-right font-medium text-danger">{v.listedPrice?.toLocaleString('vi-VN')} đ</td>
                      <td className="py-2 px-3 text-center">
                        <span className={`px-2 py-0.5 rounded-full text-xs font-bold ${v.quantity > 0 ? 'bg-green-100 text-green-700' : 'bg-red-100 text-red-700'}`}>
                          {v.quantity}
                        </span>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          ) : (
            <p className="text-sm text-gray-500 italic">Sản phẩm chưa có phiên bản nào.</p>
          )}
        </div>
      </div>

      <div className="mt-6 flex justify-end">
        <Button onClick={onClose} variant="outline">Đóng lại</Button>
      </div>
    </Modal>
  );
}
