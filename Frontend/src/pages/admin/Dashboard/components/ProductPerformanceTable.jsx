import { ImageOff } from 'lucide-react';
import { formatCurrency } from '../../../../utils/formatters';

//bảng hiển thị hiệu quả kinh doanh theo sản phẩm, sắp xếp theo lợi nhuận từ cao xuống thấp
export default function ProductPerformanceTable({ products = [] }) {
  return (
    <section className="overflow-hidden rounded-luxury bg-white shadow-card">
      <div className="border-b border-gray-100 px-6 py-5">
        <h2 className="text-xl font-bold text-gray-800">Hiệu quả kinh doanh theo sản phẩm</h2>
        <p className="mt-1 text-sm text-gray-500">
          Sắp xếp theo lợi nhuận mang lại từ cao xuống thấp.
        </p>
      </div>

      <div className="overflow-x-auto">
        <table className="min-w-full divide-y divide-gray-200">
          <thead className="bg-slate-50">
            <tr>
              <th className="w-16 px-5 py-3 text-center text-xs font-semibold uppercase tracking-wider text-gray-500">STT</th>
              <th className="min-w-64 px-5 py-3 text-left text-xs font-semibold uppercase tracking-wider text-gray-500">Tên sản phẩm</th>
              <th className="w-28 px-5 py-3 text-center text-xs font-semibold uppercase tracking-wider text-gray-500">Hình ảnh</th>
              <th className="px-5 py-3 text-right text-xs font-semibold uppercase tracking-wider text-gray-500">Số lượng bán</th>
              <th className="px-5 py-3 text-right text-xs font-semibold uppercase tracking-wider text-gray-500">Doanh thu</th>
              <th className="px-5 py-3 text-right text-xs font-semibold uppercase tracking-wider text-gray-500">Lợi nhuận</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-gray-100 bg-white">
            {products.map((product, index) => (
              <tr key={`${product.sku}-${index}`} className="transition-colors hover:bg-slate-50/70">
                <td className="px-5 py-4 text-center text-sm font-medium text-gray-500">{index + 1}</td>
                <td className="px-5 py-4">
                  <p className="font-semibold text-gray-900">{product.productName}</p>
                  <p className="mt-1 text-xs font-medium uppercase tracking-wide text-gray-500">SKU: {product.sku}</p>
                </td>
                <td className="px-5 py-4">
                  <div className="mx-auto flex h-14 w-14 items-center justify-center overflow-hidden rounded-lg border border-gray-200 bg-gray-50">
                    {product.imageUrl ? (
                      <img src={product.imageUrl} alt={product.productName} className="h-full w-full object-cover" loading="lazy" />
                    ) : (
                      <ImageOff size={21} className="text-gray-300" />
                    )}
                  </div>
                </td>
                <td className="px-5 py-4 text-right text-sm font-semibold text-gray-700">
                  {Number(product.quantitySold || 0).toLocaleString('vi-VN')}
                </td>
                <td className="px-5 py-4 text-right text-sm font-semibold text-gray-800">
                  {formatCurrency(product.revenue)}
                </td>
                <td className="px-5 py-4 text-right text-sm font-bold text-green-600">
                  {formatCurrency(product.profit)}
                </td>
              </tr>
            ))}
            {products.length === 0 && (
              <tr>
                <td colSpan="6" className="px-6 py-14 text-center text-sm text-gray-500">
                  Chưa có dữ liệu sản phẩm trong khoảng thời gian này.
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
    </section>
  );
}
