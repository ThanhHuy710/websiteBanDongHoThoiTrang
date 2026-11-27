import { Boxes, Building2, CalendarArrowDown, PackageSearch } from 'lucide-react';
import LoadingSpinner from '../../../components/ui/LoadingSpinner';
import Pagination from '../../../components/ui/Pagination';
import useInventoryManagement from './hooks/useInventoryManagement';

const STATUS_META = {
  IN_STOCK: { label: 'Đang tồn kho', className: 'bg-green-50 text-green-700 border-green-200' },
  SOLD: { label: 'Đã bán', className: 'bg-blue-50 text-blue-700 border-blue-200' },
  DAMAGED: { label: 'Hỏng hóc', className: 'bg-red-50 text-red-700 border-red-200' },
  IN_TRANSIT: { label: 'Đang luân chuyển', className: 'bg-amber-50 text-amber-700 border-amber-200' },
  IN_WARRANTY: { label: 'Đang bảo hành', className: 'bg-violet-50 text-violet-700 border-violet-200' },
};

const formatDate = (value) => value
  ? new Date(value).toLocaleDateString('vi-VN', { day: '2-digit', month: '2-digit', year: 'numeric', hour: '2-digit', minute: '2-digit' })
  : 'Không có phiếu nhập';

//danh sách tồn kho
export default function InventoryList() {
  // Lấy dữ liệu và handler từ hook quản lý danh sách kho hàng.
  const {
    branches, serials, loading, totalPages, totalElements,
    filters, updateFilter, page, setPage, limit, setLimit,
  } = useInventoryManagement();

  return (
    <div className="flex h-[calc(100vh-2rem)] flex-col gap-4 overflow-hidden text-sm">
      {/* Phần tiêu đề và bộ lọc kho hàng */}
      <header className="shrink-0 rounded-xl border border-slate-200 bg-white p-4 shadow-sm">
        <div className="flex flex-col gap-4 xl:flex-row xl:items-center xl:justify-between">
          <div className="flex items-center gap-3">
            <span className="flex h-11 w-11 items-center justify-center rounded-xl bg-gold/10 text-gold">
              <Boxes size={22} />
            </span>
            <div>
              <h1 className="text-xl font-bold text-primary">
                Danh sách kho hàng
              </h1>
              <p className="text-sm text-slate-500">
                Quản lý chi tiết từng serial vật lý trong hệ thống
              </p>
            </div>
          </div>

          <div className="grid w-full gap-3 sm:grid-cols-3 xl:w-auto xl:min-w-[720px]">
            <label className="relative">
              <Building2
                size={17}
                className="pointer-events-none absolute left-3 top-1/2 -translate-y-1/2 text-slate-400"
              />
              <select
                value={filters.branchId}
                onChange={(event) =>
                  updateFilter("branchId", event.target.value)
                }
                className="w-full appearance-none rounded-xl border border-slate-300 bg-slate-50 py-2.5 pl-10 pr-8 font-medium text-slate-700 outline-none focus:border-primary focus:ring-2 focus:ring-primary/10"
              >
                <option value="">Tất cả chi nhánh</option>
                {branches.map((branch) => (
                  <option key={branch.id} value={branch.id}>
                    {branch.name}
                  </option>
                ))}
              </select>
            </label>
            <label className="relative">
              <PackageSearch
                size={17}
                className="pointer-events-none absolute left-3 top-1/2 -translate-y-1/2 text-slate-400"
              />
              <select
                value={filters.status}
                onChange={(event) => updateFilter("status", event.target.value)}
                className="w-full appearance-none rounded-xl border border-slate-300 bg-slate-50 py-2.5 pl-10 pr-8 font-medium text-slate-700 outline-none focus:border-primary focus:ring-2 focus:ring-primary/10"
              >
                <option value="">Tất cả trạng thái</option>
                <option value="IN_STOCK">Đang tồn kho</option>
                <option value="SOLD">Đã bán</option>
                <option value="DAMAGED">Hỏng hóc</option>
              </select>
            </label>
            <label className="relative">
              <CalendarArrowDown
                size={17}
                className="pointer-events-none absolute left-3 top-1/2 -translate-y-1/2 text-slate-400"
              />
              <select
                value={filters.sortDir}
                onChange={(event) =>
                  updateFilter("sortDir", event.target.value)
                }
                className="w-full appearance-none rounded-xl border border-slate-300 bg-slate-50 py-2.5 pl-10 pr-8 font-medium text-slate-700 outline-none focus:border-primary focus:ring-2 focus:ring-primary/10"
              >
                <option value="DESC">Mới nhất</option>
                <option value="ASC">Cũ nhất</option>
              </select>
            </label>
          </div>
        </div>
      </header>

      {/* Phần bảng serial và phân trang */}
      <section className="flex min-h-0 flex-1 flex-col overflow-hidden rounded-xl border border-slate-200 bg-white shadow-sm">
        <div className="min-h-0 flex-1 overflow-auto custom-scrollbar">
          {loading ? (
            <div className="flex h-full min-h-64 items-center justify-center">
              <LoadingSpinner />
            </div>
          ) : (
            <table className="w-full min-w-[980px] border-collapse text-left">
              <thead className="sticky top-0 z-10 border-b bg-slate-50 text-xs uppercase tracking-wide text-slate-500 shadow-sm">
                <tr>
                  <th className="px-5 py-4">Sản phẩm</th>
                  <th className="px-5 py-4">SKU</th>
                  <th className="px-5 py-4">Serial vật lý</th>
                  <th className="px-5 py-4">Kho lưu trữ</th>
                  <th className="px-5 py-4">Ngày nhập</th>
                  <th className="px-5 py-4">Trạng thái</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {serials.length === 0 ? (
                  <tr>
                    <td
                      colSpan="6"
                      className="px-5 py-20 text-center text-slate-400"
                    >
                      <PackageSearch className="mx-auto mb-3" size={42} />
                      Không có serial phù hợp với bộ lọc.
                    </td>
                  </tr>
                ) : (
                  serials.map((serial) => {
                    const variant = serial.variant || {};
                    const status = STATUS_META[serial.lifeCycleStatus] || {
                      label: serial.lifeCycleStatus,
                      className: "bg-slate-50 text-slate-700 border-slate-200",
                    };
                    return (
                      <tr
                        key={serial.id}
                        className="transition hover:bg-slate-50/80"
                      >
                        <td className="px-5 py-3">
                          <div className="flex items-center gap-3">
                            <div className="h-12 w-12 shrink-0 overflow-hidden rounded-lg border bg-slate-50">
                              <img
                                src={
                                  variant.imageUrl ||
                                  "https://placehold.co/100x100?text=No+Image"
                                }
                                alt="Sản phẩm"
                                className="h-full w-full object-cover"
                              />
                            </div>
                            <div>
                              <p className="max-w-[240px] truncate font-bold text-primary">
                                {variant.product?.name || "Sản phẩm"}
                              </p>
                              <p className="mt-0.5 text-xs text-slate-500">
                                {variant.colorScheme || "—"}
                              </p>
                            </div>
                          </div>
                        </td>
                        <td className="px-5 py-3 font-mono text-xs font-semibold text-slate-700">
                          {variant.sku || "—"}
                        </td>
                        <td className="px-5 py-3">
                          <span className="rounded-lg bg-slate-100 px-2.5 py-1.5 font-mono text-xs font-bold text-primary">
                            {serial.serialNumber}
                          </span>
                        </td>
                        <td className="px-5 py-3 text-slate-600">
                          {serial.warehouse?.name || "—"}
                        </td>
                        <td className="px-5 py-3 text-slate-600">
                          {formatDate(serial.importedAt)}
                        </td>
                        <td className="px-5 py-3">
                          <span
                            className={`inline-flex rounded-full border px-3 py-1 text-xs font-bold ${status.className}`}
                          >
                            {status.label}
                          </span>
                        </td>
                      </tr>
                    );
                  })
                )}
              </tbody>
            </table>
          )}
        </div>

        <div className="shrink-0 border-t bg-white px-4">
          <Pagination
            currentPage={page}
            totalPages={totalPages}
            totalElements={totalElements}
            limit={limit}
            onChangePage={setPage}
            onChangeLimit={setLimit}
          />
        </div>
      </section>
    </div>
  );
}
