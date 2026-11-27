import {
  CheckCircle2,
  Eye,
  ExternalLink,
  Search,
  ShieldAlert,
  Wrench,
  X,
  XCircle,
  SlidersHorizontal,
  Copy
} from 'lucide-react';
import toast from 'react-hot-toast';
import Button from '../../../components/ui/Button';
import LoadingSpinner from '../../../components/ui/LoadingSpinner';
import Pagination from '../../../components/ui/Pagination';
import useWarrantyManagement from './hooks/useWarrantyManagement';
import WarrantyFilter from './components/WarrantyFilter';
import { getWarrantyClaimTypeLabel, getWarrantyStatusLabel } from '../../../utils/warrantyPolicy';

const STATUS_META = {
  PENDING: { label: 'Chờ duyệt', className: 'bg-amber-50 text-amber-700' },
  APPROVED_WAITING_SEND: { label: 'Đã duyệt - chờ gửi', className: 'bg-blue-50 text-blue-700' },
  REJECTED: { label: 'Đã từ chối', className: 'bg-red-50 text-red-700' },
  RECEIVING: { label: 'Đã nhận máy', className: 'bg-indigo-50 text-indigo-700' },
  FIXING: { label: 'Đang sửa chữa', className: 'bg-violet-50 text-violet-700' },
  COMPLETED: { label: 'Hoàn tất', className: 'bg-green-50 text-green-700' },
};

const ACTIONS = {
  PENDING: [
    { status: 'APPROVED_WAITING_SEND', label: 'Duyệt yêu cầu', icon: CheckCircle2 },
    { status: 'REJECTED', label: 'Từ chối', icon: XCircle, danger: true },
  ],
  APPROVED_WAITING_SEND: [
    { status: 'RECEIVING', label: 'Xác nhận đã nhận máy', icon: CheckCircle2 },
    { status: 'REJECTED', label: 'Từ chối', icon: XCircle, danger: true },
  ],
  RECEIVING: [{ status: 'FIXING', label: 'Bắt đầu sửa chữa', icon: Wrench }],
  FIXING: [{ status: 'COMPLETED', label: 'Hoàn tất bảo hành', icon: CheckCircle2 }],
  REJECTED: [],
  COMPLETED: [],
};

const parseImages = (value) => {
  if (!value) return [];
  try {
    const parsed = JSON.parse(value);
    return Array.isArray(parsed) ? parsed : [];
  } catch {
    return value.split(',').map((item) => item.trim()).filter(Boolean);
  }
};

const productName = (claim) =>
  claim.warranty?.serial?.variant?.product?.name
  || claim.warranty?.serial?.variant?.productName
  || 'Sản phẩm bảo hành';

function StatusBadge({ status, claimType }) {
  const meta = STATUS_META[status] || { label: status, className: 'bg-slate-100 text-slate-700' };
  return <span className={`rounded-full px-3 py-1 text-xs font-semibold ${meta.className}`}>{getWarrantyStatusLabel(status, claimType)}</span>;
}

export default function WarrantyList() {
  const {
    user,
    claims,
    loading,
    search,
    setSearch,
    filters,
    isFilterOpen,
    setIsFilterOpen,
    handleFilterChange,
    clearFilters,
    page,
    setPage,
    limit,
    setLimit,
    totalPages,
    totalElements,
    selectedClaim,
    setSelectedClaim,
    isSubmitting,
    actionForm,
    errors,
    handleSearch,
    openDetail,
    chooseAction,
    handleActionChange,
    submitStatus
  } = useWarrantyManagement();

  return (
    <div className="flex h-[calc(100vh-2rem)] flex-col space-y-4 overflow-hidden text-sm">
      {/* HEADER SECTION */}
      <div className="shrink-0 rounded-xl border border-gray-100 bg-white p-4 shadow-sm">
        <div className="flex flex-col gap-4 xl:flex-row xl:items-center xl:justify-between">
          <div>
            <h1 className="flex items-center gap-3 text-2xl font-bold text-primary">
              <ShieldAlert className="text-gold" /> Quản lý bảo hành
            </h1>
            <p className="mt-1 text-gray-500">
              Chi nhánh: <strong>{user?.branch?.name || 'Chưa xác định'}</strong>
            </p>
          </div>
          
          <div className="flex w-full max-w-xl gap-2 items-center">
            <form onSubmit={handleSearch} className="flex-1 relative">
              <Search size={18} className="absolute left-4 top-1/2 -translate-y-1/2 text-slate-400" />
              <input
                value={search}
                onChange={(event) => setSearch(event.target.value)}
                placeholder="Tìm khách hàng, serial hoặc mô tả lỗi..."
                className="w-full rounded-full border-2 border-slate-200 bg-slate-50 py-2.5 pl-11 pr-4 outline-none focus:border-primary"
              />
            </form>

            <button
              onClick={() => setIsFilterOpen(true)}
              className="flex items-center gap-2 rounded-full border-2 border-slate-200 bg-white px-4 py-2.5 font-semibold text-slate-700 transition-colors hover:bg-slate-50"
            >
              <SlidersHorizontal size={18} />
              <span className="hidden sm:inline">Bộ lọc Nâng Cao</span>
              {(filters.status !== '' || filters.sortDir !== 'DESC') && (
                <span className="flex h-5 w-5 items-center justify-center rounded-full bg-primary text-xs text-white">
                  {Number(filters.status !== '') + Number(filters.sortDir !== 'DESC')}
                </span>
              )}
            </button>
          </div>
        </div>
      </div>

      <WarrantyFilter
        isOpen={isFilterOpen}
        onClose={() => setIsFilterOpen(false)}
        filters={filters}
        handleFilterChange={handleFilterChange}
        clearFilters={clearFilters}
      />

      {/* DATA TABLE SECTION */}
      <div className="flex flex-1 flex-col overflow-hidden rounded-xl border border-slate-200 bg-white shadow-sm">
        {loading ? (
          <div className="flex flex-1 items-center justify-center"><LoadingSpinner /></div>
        ) : (
          <div className="flex-1 overflow-auto">
            <table className="w-full min-w-[1000px] text-left">
              <thead className="sticky top-0 border-b bg-slate-50 text-xs uppercase text-slate-500">
                <tr>
                  <th className="px-5 py-4">Mã phiếu</th>
                  <th className="px-5 py-4">Sản phẩm / serial</th>
                  <th className="px-5 py-4">Loại dịch vụ</th>
                  <th className="px-5 py-4">Khách hàng</th>
                  <th className="px-5 py-4">Mô tả lỗi</th>
                  <th className="px-5 py-4">Trạng thái</th>
                  <th className="px-5 py-4 text-right">Thao tác</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {claims.length === 0 ? (
                  <tr><td colSpan="7" className="py-16 text-center text-gray-400">Không có yêu cầu bảo hành phù hợp tại chi nhánh này.</td></tr>
                ) : claims.map((claim) => {
                  const buyer = claim.warranty?.buyerUser;
                  return (
                    <tr key={claim.id} className="hover:bg-slate-50/70">
                      <td className="px-5 py-4 font-medium">#{claim.id?.slice(0, 8).toUpperCase()}</td>
                      <td className="px-5 py-4"><p className="font-semibold text-primary">{productName(claim)}</p><p className="mt-1 text-xs text-gray-500">{claim.warranty?.serial?.serialNumber || '—'}</p></td>
                      <td className="px-5 py-4"><p className="font-semibold text-amber-700">{getWarrantyClaimTypeLabel(claim.claimType)}</p><p className="mt-1 text-xs text-slate-500">{claim.policyMessage}</p></td>
                      <td className="px-5 py-4"><p className="font-medium">{buyer?.fullName || buyer?.username || '—'}</p><p className="mt-1 text-xs text-gray-500">{buyer?.phoneNumber || buyer?.email || ''}</p></td>
                      <td className="max-w-xs px-5 py-4"><p className="line-clamp-2" title={claim.defectDescription}>{claim.defectDescription}</p></td>
                      <td className="px-5 py-4"><StatusBadge status={claim.processingStatus} claimType={claim.claimType} /></td>
                      <td className="px-5 py-4 text-right"><button type="button" onClick={() => openDetail(claim)} className="inline-flex items-center gap-2 rounded-lg bg-blue-50 px-3 py-2 font-semibold text-blue-700 hover:bg-blue-100"><Eye size={16} /> Xem và xử lý</button></td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}
        <div className="shrink-0 border-t p-4 mt-auto">
          <Pagination currentPage={page} totalPages={totalPages} totalElements={totalElements} limit={limit} onChangePage={setPage} onChangeLimit={(value) => { setLimit(value); setPage(0); }} />
        </div>
      </div>

      {/* ACTION MODAL */}
      {selectedClaim && (
        <div className="fixed inset-0 z-[70] flex items-center justify-center p-4">
          <button type="button" aria-label="Đóng" className="absolute inset-0 bg-slate-900/55" onClick={() => !isSubmitting && setSelectedClaim(null)} />
          <div className="relative max-h-[92vh] w-full max-w-4xl overflow-y-auto rounded-2xl bg-white shadow-2xl">
            <header className="sticky top-0 z-10 flex items-center justify-between border-b bg-white p-5">
              <div><h2 className="text-xl font-bold text-primary">Chi tiết yêu cầu</h2><div className="mt-1 flex items-center gap-2"><span className="text-sm text-gray-500">Mã bảo hành:</span><span className="text-sm text-gray-900 break-all">{selectedClaim.id}</span><button type="button" onClick={() => { navigator.clipboard.writeText(selectedClaim.id); toast.success('Đã sao chép mã bảo hành'); }} className="text-gray-400 hover:text-primary"><Copy size={14}/></button></div><div className="mt-2"><StatusBadge status={selectedClaim.processingStatus} claimType={selectedClaim.claimType} /></div></div>
              <button type="button" onClick={() => !isSubmitting && setSelectedClaim(null)} className="rounded-lg p-2 hover:bg-slate-100"><X /></button>
            </header>
            <form onSubmit={submitStatus} className="space-y-6 p-6">
              <div className="grid gap-4 md:grid-cols-2">
                <div className="rounded-xl bg-slate-50 p-4"><p className="text-xs uppercase text-gray-500">Sản phẩm</p><p className="mt-1 font-bold text-primary">{productName(selectedClaim)}</p><p className="mt-1 text-sm">Serial: {selectedClaim.warranty?.serial?.serialNumber || '—'}</p></div>
                <div className="rounded-xl bg-slate-50 p-4"><p className="text-xs uppercase text-gray-500">Khách hàng</p><p className="mt-1 font-bold">{selectedClaim.warranty?.buyerUser?.fullName || '—'}</p><p className="mt-1 text-sm">{selectedClaim.warranty?.buyerUser?.email || ''}</p></div>
                <div className="rounded-xl border border-amber-200 bg-amber-50 p-4 md:col-span-2"><p className="text-xs uppercase text-amber-600">Loại dịch vụ</p><p className="mt-1 font-bold text-primary">{getWarrantyClaimTypeLabel(selectedClaim.claimType)}</p><p className="mt-1 text-sm text-amber-700">{selectedClaim.policyMessage}</p></div>
              </div>
              <div><h3 className="mb-2 font-bold text-primary">Mô tả lỗi của khách</h3><div className="whitespace-pre-wrap rounded-xl border bg-white p-4 text-gray-700">{selectedClaim.defectDescription}</div></div>
              {parseImages(selectedClaim.attachedImages).length > 0 && (
                <div><h3 className="mb-2 font-bold text-primary">Hình ảnh minh chứng</h3><div className="flex flex-wrap gap-3">{parseImages(selectedClaim.attachedImages).map((url) => <a key={url} href={url} target="_blank" rel="noreferrer" className="relative"><img src={url} alt="Minh chứng bảo hành" className="h-24 w-24 rounded-xl border object-cover" /><ExternalLink size={14} className="absolute bottom-1 right-1 rounded bg-white p-0.5" /></a>)}</div></div>
              )}

              <div><h3 className="mb-2 font-bold text-primary">Hướng giải quyết đã cập nhật</h3><div className="whitespace-pre-wrap rounded-xl border border-amber-100 bg-amber-50/60 p-4 leading-6 text-slate-700">{selectedClaim.repairSolution || 'Nhân viên chưa cập nhật hướng giải quyết.'}</div></div>

              {ACTIONS[selectedClaim.processingStatus]?.length > 0 ? (
                <>
                  <div><h3 className="mb-3 font-bold text-primary">Chọn bước xử lý tiếp theo</h3><div className="flex flex-wrap gap-3">{ACTIONS[selectedClaim.processingStatus].map((action) => { const Icon = action.icon; const actionLabel = action.status === 'FIXING' && selectedClaim.claimType === 'NORMAL_REPAIR' ? 'Chuyển bảo hành tới hãng' : action.label; return <button key={action.status} type="button" onClick={() => chooseAction(action.status)} className={`inline-flex items-center gap-2 rounded-lg border-2 px-4 py-2.5 font-semibold ${actionForm.status === action.status ? (action.danger ? 'border-red-600 bg-red-600 text-white' : 'border-primary bg-primary text-white') : (action.danger ? 'border-red-200 text-red-600' : 'border-slate-300 text-slate-700')}`}><Icon size={17} />{actionLabel}</button>; })}</div>{errors.status && <p className="mt-2 text-xs text-danger">{errors.status}</p>}</div>
                  <div className="grid gap-4 md:grid-cols-2">
                    <div><label className="mb-1 block font-semibold">Chi phí dịch vụ</label><input type="number" min="0" name="estimatedCost" value={actionForm.estimatedCost} onChange={handleActionChange} disabled={selectedClaim.claimType !== 'NORMAL_REPAIR'} className="w-full rounded-lg border bg-slate-50 px-3 py-2.5 outline-none focus:border-primary disabled:cursor-not-allowed disabled:text-slate-500" />{selectedClaim.claimType !== 'NORMAL_REPAIR' && <p className="mt-1 text-xs text-slate-500">Mức phí do hệ thống tự động áp dụng, nhân viên không thể chỉnh sửa.</p>}{errors.estimatedCost && <p className="mt-1 text-xs text-danger">{errors.estimatedCost}</p>}</div>
                    <div className="md:col-span-2"><label className="mb-1 block font-semibold">Ghi chú vận chuyển / tiếp nhận</label><textarea rows="3" name="shippingNote" value={actionForm.shippingNote} onChange={handleActionChange} className="w-full rounded-lg border p-3 outline-none focus:border-primary" /></div>
                    <div className="md:col-span-2"><label className="mb-1 block font-semibold">Phương án và kết quả sửa chữa</label><textarea rows="4" name="repairSolution" value={actionForm.repairSolution} onChange={handleActionChange} className="w-full rounded-lg border p-3 outline-none focus:border-primary" />{errors.repairSolution && <p className="mt-1 text-xs text-danger">{errors.repairSolution}</p>}</div>
                  </div>
                  <div className="flex justify-end gap-3 border-t pt-4"><Button type="button" variant="outline" disabled={isSubmitting} onClick={() => setSelectedClaim(null)}>Đóng</Button><Button type="submit" isLoading={isSubmitting}>Xác nhận cập nhật</Button></div>
                </>
              ) : (
                <div className="flex justify-end border-t pt-4"><Button type="button" onClick={() => setSelectedClaim(null)}>Đóng</Button></div>
              )}
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
