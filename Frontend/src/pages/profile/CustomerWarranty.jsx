import { useCallback, useEffect, useMemo, useState } from 'react';
import { Camera, FileWarning, History, Plus, Search, ShieldCheck, TimerReset, X } from 'lucide-react';
import { Link, useNavigate } from 'react-router-dom';
import toast from 'react-hot-toast';
import { useAuth } from '../../contexts/AuthContext';
import ElectronicWarrantyService from '../../services/ElectronicWarrantyService';
import WarrantyClaimService from '../../services/WarrantyClaimService';
import UploadService from '../../services/UploadService';
import Button from '../../components/ui/Button';
import LoadingSpinner from '../../components/ui/LoadingSpinner';
import Pagination from '../../components/ui/Pagination';
import { WARRANTY_CLAIM_TYPE_LABELS as CLAIM_TYPE_LABELS } from '../../utils/warrantyPolicy';

const EMPTY_FORM = { warrantyId: '', claimType: '', defectDescription: '' };
const OPEN_STATUSES = new Set(['PENDING', 'APPROVED_WAITING_SEND', 'RECEIVING', 'FIXING']);
const STATUS_LABELS = {
  PENDING: 'Chờ duyệt',
  APPROVED_WAITING_SEND: 'Đã duyệt - chờ gửi',
  RECEIVING: 'Đã nhận máy',
  FIXING: 'Đang sửa chữa',
  COMPLETED: 'Hoàn tất',
  REJECTED: 'Từ chối',
};

const pageData = (response) => response?.data ?? response ?? {};
const warrantyName = (warranty) =>
  warranty?.serial?.variant?.product?.name || warranty?.serial?.variant?.productName || 'Sản phẩm bảo hành';

export default function CustomerWarranty() {
  const navigate = useNavigate();
  const { user } = useAuth();
  const userId = user?.id;
  const [warranties, setWarranties] = useState([]);
  const [claims, setClaims] = useState([]);
  const [loading, setLoading] = useState(true);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [searchInput, setSearchInput] = useState('');
  const [search, setSearch] = useState('');
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [selectedWarranty, setSelectedWarranty] = useState(null);
  const [formData, setFormData] = useState(EMPTY_FORM);
  const [errors, setErrors] = useState({});
  const [files, setFiles] = useState([]);
  const [submitting, setSubmitting] = useState(false);

  const loadData = useCallback(async () => {
    if (!userId) return;
    try {
      setLoading(true);
      const [warrantyResponse, claimResponse] = await Promise.all([
        ElectronicWarrantyService.getByUserId(userId, page, 10, search),
        WarrantyClaimService.getMine(0, 100),
      ]);
      const warrantyPage = pageData(warrantyResponse);
      const claimPage = pageData(claimResponse);
      setWarranties(warrantyPage.data || []);
      setTotalPages(warrantyPage.totalPages || 0);
      setTotalElements(warrantyPage.totalElements || 0);
      setClaims(claimPage.data || []);
    } catch (error) {
      console.error(error);
      toast.error(error.response?.data?.message || 'Không thể tải thông tin bảo hành.');
    } finally {
      setLoading(false);
    }
  }, [page, search, userId]);

  // eslint-disable-next-line react-hooks/set-state-in-effect
  useEffect(() => { loadData(); }, [loadData]);

  const claimsByWarranty = useMemo(() => {
    const result = new Map();
    claims.forEach((claim) => {
      const warrantyId = claim.warranty?.id;
      if (!warrantyId) return;
      const current = result.get(warrantyId);
      if (!current || (OPEN_STATUSES.has(claim.processingStatus) && !OPEN_STATUSES.has(current.processingStatus))) {
        result.set(warrantyId, claim);
      }
    });
    return result;
  }, [claims]);

  const openClaimModal = (warranty) => {
    const defaultType = warranty.claimEligibilities?.find((item) => item.available)?.claimType || '';
    setSelectedWarranty(warranty);
    setFormData({ warrantyId: warranty.id, claimType: defaultType, defectDescription: '' });
    setFiles([]);
    setErrors({});
    setIsModalOpen(true);
  };

  // VALIDATE FORM: Kiểm tra loại dịch vụ, mô tả lỗi và ảnh của yêu cầu bảo hành.
  const validate = () => {
    const nextErrors = {};
    if (!formData.claimType) nextErrors.claimType = 'Vui lòng chọn loại dịch vụ.';
    if (!formData.defectDescription.trim()) nextErrors.defectDescription = 'Vui lòng mô tả lỗi sản phẩm.';
    else if (formData.defectDescription.trim().length > 5000) nextErrors.defectDescription = 'Mô tả không được quá 5000 ký tự.';
    if (files.length > 5) nextErrors.files = 'Chỉ được chọn tối đa 5 ảnh.';
    if (files.some((file) => !file.type.startsWith('image/'))) nextErrors.files = 'Chỉ chấp nhận tệp hình ảnh.';
    if (files.some((file) => file.size > 5 * 1024 * 1024)) nextErrors.files = 'Mỗi ảnh không được vượt quá 5 MB.';
    setErrors(nextErrors);
    return Object.keys(nextErrors).length === 0;
  };

  const submitClaim = async (event) => {
    event.preventDefault();
    if (!validate()) return;
    try {
      setSubmitting(true);
      const imageUrls = await Promise.all(
        files.map((file) => UploadService.uploadImage(file, 'watch_store/warranty-claims')),
      );
      await WarrantyClaimService.create({
        warrantyId: formData.warrantyId,
        claimType: formData.claimType,
        defectDescription: formData.defectDescription.trim(),
        attachedImages: imageUrls.length ? JSON.stringify(imageUrls) : null,
      });
      toast.success('Đã gửi yêu cầu bảo hành. Trạng thái hiện tại: Chờ duyệt.');
      setIsModalOpen(false);
      setFormData(EMPTY_FORM);
      setSelectedWarranty(null);
      setFiles([]);
      await loadData();
    } catch (error) {
      console.error(error);
      toast.error(error.response?.data?.message || 'Không thể gửi yêu cầu bảo hành.');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <main className="min-h-screen bg-slate-50 py-10">
      <div className="mx-auto max-w-6xl px-4">
        <div className="mb-7 flex flex-col gap-4 sm:flex-row sm:items-end sm:justify-between">
          <div>
            <h1 className="flex items-center gap-3 text-3xl font-bold text-primary"><ShieldCheck className="text-gold" />Bảo hành của tôi</h1>
            <p className="mt-2 text-gray-500">Tra cứu bảo hành điện tử và gửi yêu cầu hỗ trợ trực tuyến.</p>
            <Link to="/profile/warranties" className="mt-3 inline-flex items-center gap-2 text-sm font-bold text-primary hover:text-gold"><History size={17} />Xem lịch sử yêu cầu bảo hành</Link>
          </div>
          <form
            className="flex w-full max-w-md gap-2"
            onSubmit={(event) => { event.preventDefault(); setPage(0); setSearch(searchInput.trim()); }}
          >
            <div className="relative flex-1">
              <Search size={18} className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400" />
              <input value={searchInput} onChange={(event) => setSearchInput(event.target.value)} placeholder="Tìm serial hoặc sản phẩm..." className="w-full rounded-lg border border-gray-300 py-2.5 pl-10 pr-3 outline-none focus:border-primary" />
            </div>
            <Button type="submit">Tìm</Button>
          </form>
        </div>

        {loading ? (
          <div className="flex min-h-64 items-center justify-center"><LoadingSpinner /></div>
        ) : warranties.length === 0 ? (
          <div className="rounded-2xl border border-dashed border-gray-300 bg-white py-16 text-center text-gray-500">
            <FileWarning className="mx-auto mb-3 text-gray-300" size={48} />
            Chưa có bảo hành điện tử phù hợp.
          </div>
        ) : (
          <div className="grid gap-5 md:grid-cols-3">
            {warranties.map((warranty) => {
              const claim = claimsByWarranty.get(warranty.id);
              const expired = warranty.expirationDate && new Date(warranty.expirationDate) < new Date();
              const hasOpenClaim = claim && OPEN_STATUSES.has(claim.processingStatus);
              const hasAvailableService = warranty.claimEligibilities?.some((item) => item.available);
              return (
                <article key={warranty.id} className="rounded-2xl border border-gray-100 bg-white p-6 shadow-card">
                  <div className="flex items-start justify-between gap-3">
                    <div>
                      <p className="text-xs font-semibold uppercase tracking-wider text-gold">Bảo hành điện tử</p>
                      <h2 className="mt-1 text-lg font-bold text-primary">{warrantyName(warranty)}</h2>
                      <p className="mt-1 text-sm text-gray-500">Serial: {warranty.serial?.serialNumber || '—'}</p>
                    </div>
                    <span className={`rounded-full px-3 py-1 text-xs font-semibold ${expired ? 'bg-red-50 text-danger' : 'bg-green-50 text-green-700'}`}>
                      {expired ? 'BH hãng hết hạn' : 'BH hãng còn hiệu lực'}
                    </span>
                  </div>
                  <div className="mt-5 grid grid-cols-1 gap-3 rounded-xl bg-slate-50 p-4 text-sm min-[360px]:grid-cols-2">
                    <div><p className="text-gray-500">Kích hoạt</p><p className="mt-1 font-semibold">{warranty.activationDate || '—'}</p></div>
                    <div><p className="text-gray-500">Hết hạn</p><p className="mt-1 font-semibold">{warranty.expirationDate || '—'}</p></div>
                  </div>
                  {claim && (
                    <div className="mt-4 rounded-lg border border-blue-100 bg-blue-50 px-3 py-2 text-sm text-blue-800">
                      Yêu cầu gần nhất: <strong>{STATUS_LABELS[claim.processingStatus] || claim.processingStatus}</strong>
                    </div>
                  )}
                  <Button
                    type="button"
                    className="mt-5 w-full justify-center"
                    disabled={!hasOpenClaim && !hasAvailableService}
                    onClick={() => hasOpenClaim ? navigate(`/profile/warranties/${claim.id}`) : openClaimModal(warranty)}
                  >
                    {hasOpenClaim ? <TimerReset size={17} className="mr-2" /> : <Plus size={17} className="mr-2" />}
                    {hasOpenClaim ? 'Theo dõi tiến độ' : 'Tạo yêu cầu bảo hành'}
                  </Button>
                </article>
              );
            })}
          </div>
        )}
        <Pagination currentPage={page} totalPages={totalPages} totalElements={totalElements} limit={10} onChangePage={setPage} onChangeLimit={() => {}} />
      </div>

      {isModalOpen && (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4">
          <button type="button" aria-label="Đóng" className="absolute inset-0 bg-slate-900/50" onClick={() => !submitting && setIsModalOpen(false)} />
          <div className="relative w-full max-w-xl rounded-2xl bg-white shadow-2xl">
            <header className="flex items-center justify-between border-b p-5">
              <h2 className="text-xl font-bold text-primary">Tạo yêu cầu bảo hành</h2>
              <button type="button" onClick={() => !submitting && setIsModalOpen(false)}><X className="text-gray-400" /></button>
            </header>
            <form onSubmit={submitClaim} className="space-y-5 p-5">
              <div>
                <label className="mb-1 block text-sm font-semibold text-gray-700">Loại dịch vụ *</label>
                <select
                  value={formData.claimType}
                  onChange={(event) => {
                    setFormData((current) => ({ ...current, claimType: event.target.value }));
                    setErrors((current) => ({ ...current, claimType: undefined }));
                  }}
                  className="w-full rounded-lg border border-gray-300 bg-white px-3 py-2.5 outline-none focus:border-primary"
                >
                  <option value="">-- Chọn loại dịch vụ --</option>
                  {(selectedWarranty?.claimEligibilities || []).map((item) => (
                    <option key={item.claimType} value={item.claimType} disabled={!item.available}>
                      {CLAIM_TYPE_LABELS[item.claimType] || item.claimType}{item.available ? '' : ' (Không khả dụng)'}
                    </option>
                  ))}
                </select>
                {errors.claimType && <p className="mt-1 text-xs text-danger">{errors.claimType}</p>}
                {(() => {
                  const policy = selectedWarranty?.claimEligibilities?.find((item) => item.claimType === formData.claimType);
                  if (!policy) return null;
                  return <p className={`mt-2 rounded-lg border px-3 py-2 text-sm ${policy.complimentary ? 'border-green-200 bg-green-50 text-green-700' : 'border-amber-200 bg-amber-50 text-amber-700'}`}>{policy.message}</p>;
                })()}
              </div>
              <div>
                <label className="mb-1 block text-sm font-semibold text-gray-700">Mô tả lỗi *</label>
                <textarea rows={6} value={formData.defectDescription} onChange={(event) => { setFormData((current) => ({ ...current, defectDescription: event.target.value })); setErrors((current) => ({ ...current, defectDescription: undefined })); }} className="w-full rounded-lg border border-gray-300 p-3 outline-none focus:border-primary" placeholder="Mô tả hiện tượng, thời điểm phát sinh lỗi..." />
                <div className="mt-1 flex justify-between text-xs"><span className="text-danger">{errors.defectDescription}</span><span className="text-gray-400">{formData.defectDescription.length}/5000</span></div>
              </div>
              <div>
                <label className="mb-2 block text-sm font-semibold text-gray-700">Hình ảnh minh chứng (tối đa 5 ảnh)</label>
                <label className="flex cursor-pointer flex-col items-center rounded-xl border-2 border-dashed border-gray-300 px-4 py-7 text-gray-500 hover:border-gold hover:bg-amber-50/40">
                  <Camera size={30} className="mb-2 text-gold" /><span>Chọn hình ảnh từ thiết bị</span>
                  <input type="file" multiple accept="image/*" className="hidden" onChange={(event) => { setFiles(Array.from(event.target.files || [])); setErrors((current) => ({ ...current, files: undefined })); }} />
                </label>
                {files.length > 0 && <p className="mt-2 text-sm text-gray-600">Đã chọn: {files.map((file) => file.name).join(', ')}</p>}
                <p className="mt-1 text-xs text-danger">{errors.files}</p>
              </div>
              <div className="flex justify-end gap-3 border-t pt-4">
                <Button type="button" variant="outline" disabled={submitting} onClick={() => setIsModalOpen(false)}>Hủy</Button>
                <Button type="submit" isLoading={submitting}>Gửi yêu cầu</Button>
              </div>
            </form>
          </div>
        </div>
      )}
    </main>
  );
}
