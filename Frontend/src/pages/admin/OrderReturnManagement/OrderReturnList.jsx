import { PackageX, Search, ShieldCheck } from 'lucide-react';
import LoadingSpinner from '../../../components/ui/LoadingSpinner';
import Pagination from '../../../components/ui/Pagination';
import ProcessReturnModal from './components/ProcessReturnModal';
import useOrderReturnManagement from './hooks/useOrderReturnManagement';

export default function OrderReturnList() {
  // Lấy dữ liệu và handler từ hook quản lý hàng hoàn.
  const {
    visibleOrders, loading, page, setPage, limit, setLimit, totalPages, totalElements,
    search, setSearch, selectedOrderId, setSelectedOrderId, loadOrders,
  } = useOrderReturnManagement();

  return (
    <div className="flex h-[calc(100vh-2rem)] flex-col gap-4 overflow-hidden text-sm">
      {/* Phần tiêu đề và tìm kiếm đơn hoàn */}
      <header className="shrink-0 rounded-xl border border-slate-200 bg-white p-4 shadow-sm">
        <div className="flex flex-col gap-4 lg:flex-row lg:items-center lg:justify-between">
          <div className="flex items-center gap-3">
            <span className="rounded-xl bg-red-50 p-3 text-red-600">
              <PackageX size={24} />
            </span>
            <div>
              <h1 className="text-xl font-bold text-primary">
                Hàng hoàn / Bị bom
              </h1>
              <p className="text-sm text-slate-500">
                Kiểm tra vật lý từng serial trước khi nhập lại kho
              </p>
            </div>
          </div>
          <div className="relative w-full max-w-md">
            <Search
              className="absolute left-4 top-1/2 -translate-y-1/2 text-slate-400"
              size={18}
            />
            <input
              value={search}
              onChange={(event) => setSearch(event.target.value)}
              placeholder="Tìm mã đơn hoặc khách hàng..."
              className="w-full rounded-full border-2 border-slate-300 bg-slate-50 py-2.5 pl-11 pr-4 outline-none transition focus:border-primary focus:bg-white focus:ring-4 focus:ring-primary/10"
            />
          </div>
        </div>
      </header>

      {/* Phần bảng đơn hoàn và phân trang */}
      <section className="flex min-h-0 flex-1 flex-col overflow-hidden rounded-xl border border-slate-200 bg-white shadow-sm">
        <div className="min-h-0 flex-1 overflow-auto">
          {loading ? (
            <div className="flex h-full items-center justify-center">
              <LoadingSpinner />
            </div>
          ) : (
            <table className="w-full min-w-[850px] border-collapse text-left">
              <thead className="sticky top-0 z-10 border-b bg-slate-50 text-slate-600">
                <tr>
                  <th className="px-5 py-4 font-semibold">Mã đơn</th>
                  <th className="px-5 py-4 font-semibold">Khách hàng</th>
                  <th className="px-5 py-4 font-semibold">Ngày đặt</th>
                  <th className="px-5 py-4 font-semibold">
                    Chi nhánh tiếp nhận
                  </th>
                  <th className="px-5 py-4 font-semibold">Trạng thái</th>
                  <th className="px-5 py-4 text-right font-semibold">
                    Thao tác
                  </th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {visibleOrders.length === 0 ? (
                  <tr>
                    <td
                      colSpan="6"
                      className="px-5 py-20 text-center text-slate-400"
                    >
                      <PackageX className="mx-auto mb-3" size={42} />
                      Không có đơn hoàn nào đang chờ kiểm kho.
                    </td>
                  </tr>
                ) : (
                  visibleOrders.map((order) => (
                    <tr
                      key={order.id}
                      className="transition hover:bg-slate-50/80"
                    >
                      <td className="px-5 py-4 font-mono text-xs font-bold text-primary">
                        #{order.id?.slice(0, 8).toUpperCase()}
                      </td>
                      <td className="px-5 py-4">
                        <p className="font-semibold text-slate-800">
                          {order.user?.fullName ||
                            order.userName ||
                            "Khách hàng"}
                        </p>
                      </td>
                      <td className="px-5 py-4 text-slate-600">
                        {order.createdAt
                          ? new Date(order.createdAt).toLocaleDateString(
                              "vi-VN",
                            )
                          : "—"}
                      </td>
                      <td className="px-5 py-4 text-slate-600">
                        {order.branch?.name || "—"}
                      </td>
                      <td className="px-5 py-4">
                        <span className="rounded-full bg-red-50 px-3 py-1 text-xs font-bold text-red-700">
                          Chờ kiểm hàng hoàn
                        </span>
                      </td>
                      <td className="px-5 py-4 text-right">
                        <button
                          type="button"
                          onClick={() => setSelectedOrderId(order.id)}
                          className="inline-flex items-center gap-2 rounded-lg bg-primary px-4 py-2 text-xs font-bold text-white shadow-sm hover:bg-primary/90"
                        >
                          <ShieldCheck size={16} />
                          Kiểm tra & Nhập kho
                        </button>
                      </td>
                    </tr>
                  ))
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
            onChangeLimit={(value) => {
              setLimit(value);
              setPage(0);
            }}
          />
        </div>
      </section>

      {/* Modal kiểm tra tình trạng từng serial hoàn về */}
      {selectedOrderId && (
        <ProcessReturnModal
          orderId={selectedOrderId}
          onClose={() => setSelectedOrderId(null)}
          onProcessed={() => {
            setSelectedOrderId(null);
            loadOrders();
          }}
        />
      )}
    </div>
  );
}
