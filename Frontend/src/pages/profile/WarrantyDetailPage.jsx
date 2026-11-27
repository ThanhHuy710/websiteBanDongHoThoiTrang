import { useCallback, useEffect, useMemo, useState } from 'react';
import { ArrowLeft, Check, Clock3, ImageOff, MapPin, PackageCheck, Phone, ShieldCheck, Truck, Wrench, X, XCircle } from 'lucide-react';
import { Link, useParams } from 'react-router-dom';
import toast from 'react-hot-toast';
import WarrantyClaimService from '../../services/WarrantyClaimService';
import { getWarrantyClaimTypeLabel, getWarrantyStatusLabel } from '../../utils/warrantyPolicy';
import LoadingSpinner from '../../components/ui/LoadingSpinner';

const STEPS = [
  { status: 'PENDING', label: 'Chờ duyệt', icon: Clock3 },
  { status: 'APPROVED_WAITING_SEND', label: 'Chờ gửi máy', icon: ShieldCheck },
  { status: 'RECEIVING', label: 'Đã nhận máy', icon: PackageCheck },
  { status: 'FIXING', label: 'Đang sửa chữa', icon: Wrench },
  { status: 'COMPLETED', label: 'Hoàn tất', icon: Check },
];

const parseImages = (value) => {
  if (Array.isArray(value)) return value.filter(Boolean);
  if (!value || typeof value !== 'string') return [];
  try {
    const parsed = JSON.parse(value);
    return Array.isArray(parsed) ? parsed.filter(Boolean) : [parsed].filter(Boolean);
  } catch {
    return value.split(',').map((item) => item.trim()).filter(Boolean);
  }
};

const formatCurrency = (value) => value === null || value === undefined || value === ''
  ? 'Chưa cập nhật'
  : new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(Number(value));

const productName = (claim) => claim?.warranty?.serial?.variant?.product?.name
  || claim?.warranty?.serial?.variant?.productName
  || 'Sản phẩm bảo hành';

export default function WarrantyDetailPage() {
  const { id } = useParams();
  const [claim, setClaim] = useState(null);
  const [loading, setLoading] = useState(true);

  const loadClaim = useCallback(async () => {
    try {
      setLoading(true);
      const response = await WarrantyClaimService.getById(id);
      setClaim(response?.data || null);
    } catch (error) {
      console.error(error);
      toast.error(error.response?.data?.message || 'Không thể tải chi tiết bảo hành.');
    } finally {
      setLoading(false);
    }
  }, [id]);

  // eslint-disable-next-line react-hooks/set-state-in-effect
  useEffect(() => { loadClaim(); }, [loadClaim]);

  const images = useMemo(() => parseImages(claim?.attachedImages), [claim?.attachedImages]);

  if (loading) return <main className="flex min-h-[60vh] items-center justify-center"><LoadingSpinner /></main>;
  if (!claim) return <main className="min-h-[60vh] bg-slate-50 px-4 py-20 text-center"><p className="text-slate-500">Không tìm thấy phiếu bảo hành.</p><Link to="/profile/warranties" className="mt-4 inline-flex font-bold text-primary">Quay lại lịch sử</Link></main>;

  const rejected = claim.processingStatus === 'REJECTED';
  const currentIndex = rejected ? 0 : Math.max(STEPS.findIndex((step) => step.status === claim.processingStatus), 0);
  const steps = STEPS.map((step) => ({
    ...step,
    label: step.status === 'FIXING'
      ? getWarrantyStatusLabel(step.status, claim.claimType)
      : step.label,
  }));

  return (
    <main className="min-h-screen bg-slate-50 py-6 sm:py-10">
      <div className="mx-auto max-w-6xl px-4">
        <Link to="/profile/warranties" className="mb-5 inline-flex items-center gap-2 text-sm font-bold text-slate-600 hover:text-primary"><ArrowLeft size={18} />Quay lại Lịch Sử Bảo hành</Link>

        <header className="overflow-hidden rounded-2xl bg-gradient-to-r from-[#071b33] via-[#0f3159] to-[#071b33] px-5 py-6 text-white shadow-xl sm:px-8">
          <div className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
            <div><p className="text-xs font-bold uppercase tracking-[0.22em] text-amber-300">WatchStore Care</p><h1 className="mt-2 text-2xl font-bold">Chi tiết bảo hành</h1><p className="mt-1 font-mono text-sm text-slate-300">Mã phiếu: #{claim.id}</p></div>
            <div className="rounded-xl border border-white/15 bg-white/10 px-4 py-3"><p className="text-xs text-slate-300">Sản phẩm</p><p className="mt-1 font-bold">{productName(claim)}</p><p className="mt-1 text-xs text-slate-300">Serial: {claim.warranty?.serial?.serialNumber || '—'}</p></div>
            <div className="rounded-xl border border-white/15 bg-white/10 px-4 py-3"><p className="text-xs text-slate-300">Loại dịch vụ</p><p className="mt-1 font-bold">{getWarrantyClaimTypeLabel(claim.claimType)}</p><p className="mt-1 text-xs text-slate-300">{claim.policyMessage}</p></div>
          </div>
        </header>

        <div className="mt-5 space-y-5">
          {rejected && <div className="flex gap-3 rounded-2xl border border-red-200 bg-red-50 p-4 text-red-700"><XCircle className="shrink-0" /><div><p className="font-bold">Yêu cầu đã bị từ chối</p><p className="text-sm">Quy trình dừng tại bước chờ duyệt. Vui lòng liên hệ chi nhánh để được hỗ trợ.</p></div></div>}

          <section className="rounded-2xl border border-amber-200 bg-white p-4 shadow-sm sm:p-6">
            <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
              <div className="flex items-start gap-3"><span className="rounded-xl bg-primary p-2.5 text-amber-300"><MapPin size={20} /></span><div><p className="text-xs font-bold uppercase tracking-wider text-amber-600">Chi nhánh tiếp nhận</p><h2 className="mt-1 font-bold text-primary">{claim.branch?.name || 'Đang xác định chi nhánh'}</h2><p className="mt-1 text-sm text-slate-600">{claim.branch?.detailedAddress || 'Địa chỉ đang cập nhật'}</p></div></div>
              <p className="flex items-center gap-2 rounded-xl bg-slate-50 px-4 py-2 text-sm font-semibold text-slate-700"><Phone size={16} className="text-gold" />{claim.branch?.phoneNumber || 'Chưa cập nhật SĐT'}</p>
            </div>
          </section>

          <section className={`overflow-x-auto rounded-2xl border p-5 shadow-sm sm:p-7 ${rejected ? 'border-red-200 bg-red-50/40' : 'border-slate-200 bg-white'}`}>
            <div className="mx-auto flex min-w-[680px] max-w-4xl items-start">
              {steps.map((step, index) => {
                const Icon = step.icon;
                const reached = !rejected && index <= currentIndex;
                const failed = rejected && index === 0;
                return <div key={step.status} className="relative flex flex-1 flex-col items-center text-center">{index > 0 && <span className={`absolute right-1/2 top-5 h-0.5 w-full ${reached ? 'bg-amber-400' : 'bg-slate-200'}`} />}<span className={`relative z-10 flex h-10 w-10 items-center justify-center rounded-full border-2 ${failed ? 'border-red-500 bg-red-500 text-white' : reached ? 'border-amber-400 bg-primary text-amber-300' : 'border-slate-200 bg-white text-slate-400'}`}>{failed ? <X size={18} /> : <Icon size={18} />}</span><span className={`mt-3 px-1 text-xs font-bold sm:text-sm ${failed ? 'text-red-600' : reached ? 'text-primary' : 'text-slate-400'}`}>{step.label}</span></div>;
              })}
            </div>
          </section>

          <div className="grid gap-5 lg:grid-cols-2">
            <section className="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm sm:p-6">
              <h2 className="text-lg font-bold text-primary">Lỗi khách báo</h2>
              <p className="mt-3 whitespace-pre-wrap text-sm leading-7 text-slate-700">{claim.defectDescription || 'Chưa có mô tả.'}</p>
              <h3 className="mt-6 text-xs font-bold uppercase tracking-wider text-slate-400">Ảnh đính kèm</h3>
              {images.length ? <div className="mt-3 grid grid-cols-2 gap-3 sm:grid-cols-3">{images.map((url, index) => <a key={`${url}-${index}`} href={url} target="_blank" rel="noreferrer" className="overflow-hidden rounded-xl border bg-slate-100"><img src={url} alt={`Ảnh lỗi ${index + 1}`} className="aspect-square w-full object-cover transition hover:scale-105" /></a>)}</div> : <div className="mt-3 flex items-center gap-2 rounded-xl bg-slate-50 p-4 text-sm text-slate-500"><ImageOff size={18} />Không có ảnh đính kèm.</div>}
            </section>

            <section className="rounded-2xl border border-amber-200 bg-white p-5 shadow-sm sm:p-6">
              <h2 className="text-lg font-bold text-primary">Phản hồi kỹ thuật</h2>
              <dl className="mt-3 divide-y divide-slate-100">
                <div className="py-4"><dt className="text-xs font-bold uppercase tracking-wider text-slate-400">Hướng xử lý</dt><dd className="mt-2 whitespace-pre-wrap text-sm leading-7 text-slate-700">{claim.repairSolution || 'Kỹ thuật viên chưa cập nhật.'}</dd></div>
                <div className="py-4"><dt className="text-xs font-bold uppercase tracking-wider text-slate-400">Chi phí dịch vụ</dt><dd className="mt-2 text-lg font-bold text-amber-600">{formatCurrency(claim.estimatedCost)}</dd><p className="mt-1 text-xs text-slate-500">Các dịch vụ đặc quyền áp dụng mức phí tự động của hệ thống.</p></div>
                <div className="py-4"><dt className="flex items-center gap-2 text-xs font-bold uppercase tracking-wider text-slate-400"><Truck size={15} />Mã vận đơn gửi bảo hành</dt><dd className="mt-2 break-all text-sm font-semibold">{claim.outboundTrackingCode || 'Chưa có mã vận đơn.'}</dd></div>
              </dl>
            </section>
          </div>
        </div>
      </div>
    </main>
  );
}
