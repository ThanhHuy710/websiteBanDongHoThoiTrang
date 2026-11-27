import { AlertTriangle, CheckCircle2, PackageX } from 'lucide-react';

//cảnh báo tồn kho thấp, hiển thị danh sách các SKU đang bằng hoặc thấp hơn ngưỡng tối thiểu
export default function LowStockAlertWidget({ alerts = [], totalElements = 0 }) {
  if (alerts.length === 0) {
    return (
      <section className="mb-8 rounded-luxury border border-emerald-200 bg-emerald-50 p-5 shadow-sm sm:p-6">
        <div className="flex items-center gap-3 text-emerald-800">
          <CheckCircle2 className="shrink-0" size={24} />
          <div>
            <h2 className="font-bold">Tồn kho đang an toàn</h2>
            <p className="mt-1 text-sm">Không có SKU nào chạm ngưỡng cảnh báo toàn hệ thống.</p>
          </div>
        </div>
      </section>
    );
  }

  return (
    <section className="mb-8 overflow-hidden rounded-luxury border border-red-200 bg-white shadow-card">
      <header className="flex flex-col gap-3 border-b border-red-100 bg-red-50 px-4 py-4 sm:flex-row sm:items-center sm:justify-between sm:px-6">
        <div className="flex items-start gap-3 text-red-800">
          <span className="rounded-lg bg-red-100 p-2"><AlertTriangle size={22} /></span>
          <div>
            <h2 className="text-lg font-bold">Cảnh báo hết hàng toàn hệ thống</h2>
            <p className="mt-1 text-sm text-red-700">Có {totalElements} SKU đang bằng hoặc thấp hơn ngưỡng tối thiểu.</p>
          </div>
        </div>
        <span className="inline-flex w-fit items-center gap-2 rounded-full bg-red-600 px-3 py-1 text-xs font-bold text-white">
          <PackageX size={15} /> Cần nhập hàng
        </span>
      </header>

      <div className="overflow-x-auto">
        <table className="min-w-full whitespace-nowrap text-sm">
          <thead className="bg-slate-50 text-left text-xs uppercase tracking-wide text-slate-500">
            <tr>
              <th className="px-4 py-3 sm:px-6">Sản phẩm</th>
              <th className="px-4 py-3">SKU</th>
              <th className="px-4 py-3 text-center">Tổng tồn</th>
              <th className="px-4 py-3 text-center sm:px-6">Ngưỡng</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-100">
            {alerts.map((alert) => (
              <tr key={alert.variantId} className="hover:bg-red-50/50">
                <td className="max-w-[16rem] truncate px-4 py-3 font-semibold text-slate-800 sm:px-6" title={alert.productName}>{alert.productName}</td>
                <td className="px-4 py-3 font-mono text-xs text-slate-600">{alert.sku}</td>
                <td className="px-4 py-3 text-center font-bold text-red-600">{alert.totalStock}</td>
                <td className="px-4 py-3 text-center text-slate-600 sm:px-6">{alert.lowStockThreshold}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </section>
  );
}
