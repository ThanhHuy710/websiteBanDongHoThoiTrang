import { Edit, Trash2, Eye } from 'lucide-react';
import LoadingSpinner from '../../../../../components/ui/LoadingSpinner';

//hiển thị bảng sản phẩm
export default function ProductTable({
  products,
  loading,
  onDetail,
  onEdit,
  onDelete,
  calculateDisplayPrice,
  calculateTotalStock
}) {
  if (loading) {
    return (
      <div className="flex-1 flex justify-center items-center py-20">
        <LoadingSpinner />
      </div>
    );
  }

  return (
    <div className="overflow-auto flex-1 custom-scrollbar">
      <table className="w-full text-left border-collapse min-w-[1000px]">
        <thead className="sticky top-0 bg-slate-50 z-10 shadow-sm">
          <tr className="bg-slate-50 text-sm text-gray-600 font-sans border-b border-gray-200">
            <th className="py-4 px-5 font-semibold w-20">Ảnh</th>
            <th className="py-4 px-5 font-semibold min-w-[200px]">Sản phẩm & Thương hiệu</th>
            <th className="py-4 px-5 font-semibold min-w-[150px]">Phân loại & Kiểu máy</th>
            <th className="py-4 px-5 font-semibold min-w-[180px]">Thông số kỹ thuật</th>
            <th className="py-4 px-5 font-semibold min-w-[160px]">Giá tiền</th>
            <th className="py-4 px-5 font-semibold text-center">Tồn kho</th>
            <th className="py-4 px-5 font-semibold text-center w-28">Thao tác</th>
          </tr>
        </thead>
        <tbody className="text-sm font-sans divide-y divide-gray-100">
          {products.length > 0 ? products.map((prod) => {
            const displayImg = prod.variants?.[0]?.imageUrl || '';
            const totalStock = calculateTotalStock(prod.variants);
            return (
              <tr key={prod.id} className="hover:bg-slate-50/80 transition-colors">
                <td className="py-3 px-5">
                  <div className="w-10 h-10 bg-gray-50 rounded-lg overflow-hidden border border-gray-100 flex items-center justify-center">
                    {displayImg ? (
                      <img
                        src={displayImg}
                        alt={prod.name}
                        className="w-full h-full object-cover mix-blend-multiply"
                        onError={(e) => { e.target.onerror = null; e.target.src = '/watch.png'; }}
                      />
                    ) : (
                      <img src="/watch.png" alt="Fallback" className="w-full h-full object-cover mix-blend-multiply" />
                    )}
                  </div>
                </td>
                <td className="py-3 px-5">
                  <span className=" font-bold text-primary">{prod.name}</span>
                  <span className="text-gray-500 ml-2">({prod.brand?.name || prod.brand?.id || '--'})</span>
                </td>
                <td className="py-3 px-5 text-gray-700">
                  {prod.watchType?.name || '--'} - {prod.movementType?.name || '--'}
                </td>
                <td className="py-3 px-5 text-gray-600">
                  {prod.glassMaterial?.name || '--'} | {prod.dialSize || '--'} | {prod.waterResistance || '--'}
                </td>
                <td className="py-3 px-5 font-bold text-danger whitespace-nowrap">
                  {calculateDisplayPrice(prod.variants)}
                </td>
                <td className="py-3 px-5 text-center">
                  <span className={`inline-flex px-2 py-1 rounded-md text-xs font-bold ${totalStock > 0 ? 'bg-green-50 text-green-700' : 'bg-red-50 text-red-700'}`}>
                    {totalStock > 0 ? totalStock : 'Hết hàng'}
                  </span>
                </td>
                <td className="py-3 px-5 text-center">
                  <div className="flex justify-center items-center gap-2">
                    <button
                      onClick={() => onDetail(prod)}
                      className="p-1.5 text-gray-400 hover:text-primary transition-colors"
                      title="Xem chi tiết"
                    >
                      <Eye size={16} />
                    </button>
                    <button
                      onClick={() => onEdit(prod)}
                      className="p-1.5 text-blue-600 hover:bg-blue-50 rounded-lg transition-colors"
                      title="Sửa"
                    >
                      <Edit size={16} />
                    </button>
                    <button
                      onClick={() => onDelete(prod.id)}
                      className="p-1.5 text-danger hover:bg-red-50 rounded-lg transition-colors"
                      title="Xóa/Ẩn"
                    >
                      <Trash2 size={16} />
                    </button>
                  </div>
                </td>
              </tr>
            )
          }) : (
            <tr>
              <td colSpan="7" className="py-16 text-center text-gray-400">
                Không tìm thấy sản phẩm nào
              </td>
            </tr>
          )}
        </tbody>
      </table>
    </div>
  );
}
