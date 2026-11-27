import { useCallback, useEffect, useState } from 'react';
import { ArrowRight, CalendarDays, FileWarning, MapPin, ShieldCheck, Wrench } from 'lucide-react';
import { Link } from 'react-router-dom';
import toast from 'react-hot-toast';
import WarrantyClaimService from '../../services/WarrantyClaimService';
import LoadingSpinner from '../../components/ui/LoadingSpinner';
import Pagination from '../../components/ui/Pagination';
import { getWarrantyClaimTypeLabel, getWarrantyStatusLabel } from '../../utils/warrantyPolicy';

const STATUS_META = {
  PENDING: { label: 'Chờ duyệt', className: 'border-amber-200 bg-amber-50 text-amber-700' },
  APPROVED_WAITING_SEND: { label: 'Chờ gửi máy', className: 'border-blue-200 bg-blue-50 text-blue-700' },
  REJECTED: { label: 'Đã từ chối', className: 'border-red-200 bg-red-50 text-red-700' },
  RECEIVING: { label: 'Đã nhận máy', className: 'border-indigo-200 bg-indigo-50 text-indigo-700' },
  FIXING: { label: 'Đang sửa chữa', className: 'border-violet-200 bg-violet-50 text-violet-700' },
  COMPLETED: { label: 'Hoàn tất', className: 'border-green-200 bg-green-50 text-green-700' },
};

const productName = (claim) => claim?.warranty?.serial?.variant?.product?.name
  || claim?.warranty?.serial?.variant?.productName
  || 'Sản phẩm bảo hành';

const formatDate = (value) => value
  ? new Date(value).toLocaleDateString('vi-VN', { day: '2-digit', month: '2-digit', year: 'numeric', hour: '2-digit', minute: '2-digit' })
  : '—';

export default function WarrantyHistoryPage() {
  const [claims, setClaims] = useState([]);
  const [loading, setLoading] = useState(true);
  const [page, setPage] = useState(0);
  const [limit, setLimit] = useState(10);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);

  const loadClaims = useCallback(async () => {
    try {
      setLoading(true);
      const response = await WarrantyClaimService.getMine(page, limit);
      const pageResult = response?.data || {};
      setClaims(pageResult.data || []);
      setTotalPages(pageResult.totalPages || 0);
      setTotalElements(pageResult.totalElements || 0);
    } catch (error) {
      console.error(error);
      toast.error(error.response?.data?.message || 'Không thể tải Lịch Sử Bảo hành.');
    } finally {
      setLoading(false);
    }
  }, [limit, page]);

  // eslint-disable-next-line react-hooks/set-state-in-effect
  useEffect(() => { loadClaims(); }, [loadClaims]);

  return (
    <main className="min-h-screen bg-slate-50 py-8 sm:py-10">
      <div className="mx-auto max-w-6xl px-4">
        <header className="mb-7 flex flex-col gap-4 sm:flex-row sm:items-end sm:justify-between">
          <div>
            <p className="text-xs font-bold uppercase tracking-[0.2em] text-gold">WatchStore Care</p>
            <h1 className="mt-2 flex items-center gap-3 text-2xl font-bold text-primary sm:text-3xl"><ShieldCheck className="text-gold" />Lịch Sử Bảo hành</h1>
            <p className="mt-2 text-sm text-slate-500">Theo dõi toàn bộ yêu cầu bảo hành đã gửi và tiến độ xử lý.</p>
          </div>
          <Link to="/kiem-tra-bao-hanh" className="inline-flex items-center justify-center rounded-xl border border-primary px-4 py-2.5 text-sm font-bold text-primary transition hover:bg-primary hover:text-white">Tra cứu thẻ bảo hành</Link>
        </header>

        {loading ? (
          <div className="flex min-h-72 items-center justify-center"><LoadingSpinner /></div>
        ) : claims.length === 0 ? (
          <div className="rounded-2xl border border-dashed border-slate-300 bg-white py-20 text-center text-slate-500">
            <FileWarning className="mx-auto mb-3 text-slate-300" size={48} />
            <p className="font-semibold">Bạn chưa có yêu cầu bảo hành nào.</p>
            <Link to="/kiem-tra-bao-hanh" className="mt-4 inline-flex text-sm font-bold text-primary hover:text-gold">Xem bảo hành điện tử</Link>
          </div>
        ) : (
          <div className="space-y-4">
            {claims.map((claim) => {
              const status = STATUS_META[claim.processingStatus] || { label: claim.processingStatus, className: 'border-slate-200 bg-slate-50 text-slate-700' };
              return (
                <article key={claim.id} className="overflow-hidden rounded-2xl border border-slate-200 bg-white shadow-sm transition hover:-translate-y-0.5 hover:shadow-md">
                  <div className="grid gap-5 p-5 sm:p-6 lg:grid-cols-[1.35fr_1fr_auto] lg:items-center">
                    <div className="min-w-0">
                      <div className="flex flex-wrap items-center gap-2">
                        <span className={`rounded-full border px-3 py-1 text-xs font-bold ${status.className}`}>{getWarrantyStatusLabel(claim.processingStatus, claim.claimType)}</span>
                        <span className="rounded-full border border-gold/30 bg-amber-50 px-3 py-1 text-xs font-bold text-amber-700">{getWarrantyClaimTypeLabel(claim.claimType)}</span>
                        <span className="font-mono text-xs text-slate-400">#{claim.id?.slice(0, 12)}</span>
                      </div>
                      <h2 className="mt-3 truncate text-lg font-bold text-primary">{productName(claim)}</h2>
                      <p className="mt-1 text-sm text-slate-500">Serial: <strong className="text-slate-700">{claim.warranty?.serial?.serialNumber || '—'}</strong></p>
                      <p className="mt-3 line-clamp-2 text-sm leading-6 text-slate-600">{claim.defectDescription}</p>
                      {claim.policyMessage && <p className="mt-2 text-xs font-semibold text-amber-700">{claim.policyMessage}</p>}
                    </div>

                    <div className="space-y-2 rounded-xl bg-slate-50 p-4 text-sm text-slate-600">
                      <p className="flex items-center gap-2"><CalendarDays size={16} className="text-gold" />Ngày gửi: {formatDate(claim.receiptDate)}</p>
                      <p className="flex items-start gap-2"><MapPin size={16} className="mt-0.5 shrink-0 text-gold" /><span>{claim.branch?.name || 'Đang xác định chi nhánh'}</span></p>
                      <p className="flex items-center gap-2"><Wrench size={16} className="text-gold" />{claim.repairSolution ? 'Đã có hướng xử lý' : 'Chưa có hướng xử lý'}</p>
                    </div>

                    <Link to={`/profile/warranties/${claim.id}`} className="inline-flex items-center justify-center gap-2 rounded-xl bg-primary px-5 py-3 text-sm font-bold text-white transition hover:bg-primary/90">Xem chi tiết<ArrowRight size={17} /></Link>
                  </div>
                </article>
              );
            })}
          </div>
        )}

        <div className="mt-6 rounded-xl bg-white px-3 shadow-sm"><Pagination currentPage={page} totalPages={totalPages} totalElements={totalElements} limit={limit} onChangePage={setPage} onChangeLimit={(value) => { setLimit(value); setPage(0); }} /></div>
      </div>
    </main>
  );
}
