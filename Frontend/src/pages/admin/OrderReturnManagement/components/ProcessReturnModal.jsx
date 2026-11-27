import { useEffect, useMemo, useState } from 'react';
import { AlertTriangle, CheckCircle2, Loader2, PackageCheck, X } from 'lucide-react';
import toast from 'react-hot-toast';
import OrderService from '../../../../services/OrderService';

const productName = (detail) => detail?.variant?.product?.name || 'Sản phẩm';
const productImage = (detail) => detail?.variant?.imageUrl || detail?.variant?.product?.imageUrl;

//hoàn hàng 
export default function ProcessReturnModal({ orderId, onClose, onProcessed }) {
  const [order, setOrder] = useState(null);
  const [decisions, setDecisions] = useState({});
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    let active = true;
    const loadOrder = async () => {
      try {
        setLoading(true);
        const response = await OrderService.getReturnedOrder(orderId);
        if (active) setOrder(response?.data || null);
      } catch (error) {
        console.error(error);
        toast.error(error.response?.data?.message || 'Không thể tải chi tiết hàng hoàn.');
        onClose();
      } finally {
        if (active) setLoading(false);
      }
    };
    loadOrder();
    return () => { active = false; };
  }, [onClose, orderId]);

  const details = useMemo(() => order?.details || [], [order]);
  const canSubmit = useMemo(() => details.length > 0 && details.every((detail) => {
    const serialId = detail.physicalSerial?.id;
    const decision = decisions[serialId];
    return decision?.condition
      && (decision.condition !== 'DAMAGED' || decision.note?.trim());
  }), [decisions, details]);

  const selectCondition = (serialId, condition) => {
    setDecisions((current) => ({
      ...current,
      [serialId]: { ...current[serialId], condition, note: condition === 'INTACT' ? '' : current[serialId]?.note || '' },
    }));
  };

  const updateNote = (serialId, note) => {
    setDecisions((current) => ({
      ...current,
      [serialId]: { ...current[serialId], note },
    }));
  };

  // VALIDATE FORM: Chỉ xử lý hoàn hàng khi tất cả serial đã được đánh giá.
  const handleSubmit = async () => {
    if (!canSubmit || submitting) return;
    const items = details.map((detail) => {
      const serialId = detail.physicalSerial.id;
      return {
        serialId,
        condition: decisions[serialId].condition,
        note: decisions[serialId].note?.trim() || null,
      };
    });

    try {
      setSubmitting(true);
      await OrderService.processReturnedOrder(orderId, items);
      toast.success('Đã kiểm tra và nhập kho hàng hoàn thành công.');
      onProcessed();
    } catch (error) {
      console.error(error);
      toast.error(error.response?.data?.message || 'Không thể hoàn tất xử lý hàng hoàn.');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="fixed inset-0 z-[70] flex items-center justify-center p-3 sm:p-6" role="dialog" aria-modal="true">
      <button type="button" aria-label="Đóng" className="absolute inset-0 bg-slate-950/60 backdrop-blur-sm" onClick={() => !submitting && onClose()} />
      <section className="relative flex max-h-[92vh] w-full max-w-5xl flex-col overflow-hidden rounded-2xl bg-white shadow-2xl">
        <header className="flex shrink-0 items-start justify-between bg-primary px-5 py-5 text-white sm:px-7">
          <div>
            <p className="text-xs font-bold uppercase tracking-[0.2em] text-amber-300">Kiểm kho vật lý</p>
            <h2 className="mt-1 text-xl font-bold">Kiểm tra & nhập kho hàng hoàn</h2>
            <p className="mt-1 text-sm text-slate-300 flex items-start gap-1">
              Đơn hàng: <span className="break-all font-mono">{orderId}</span>
            </p>
          </div>
          <button type="button" aria-label="Đóng" onClick={() => !submitting && onClose()} className="rounded-full bg-white/10 p-2 hover:bg-white/20"><X size={20} /></button>
        </header>

        {loading ? (
          <div className="flex min-h-72 items-center justify-center"><Loader2 className="animate-spin text-primary" size={34} /></div>
        ) : (
          <div className="min-h-0 flex-1 overflow-y-auto p-4 sm:p-6">
            <div className="mb-5 flex gap-3 rounded-xl border border-amber-200 bg-amber-50 p-4 text-sm text-amber-900">
              <AlertTriangle className="shrink-0 text-amber-600" size={20} />
              <p>Phải kiểm tra trực tiếp từng sản phẩm. Hàng nguyên vẹn sẽ quay lại tồn bán; hàng hỏng chỉ được đánh dấu lỗi và không cộng tồn.</p>
            </div>

            <div className="space-y-4">
              {details.map((detail) => {
                const serial = detail.physicalSerial;
                const decision = decisions[serial?.id] || {};
                return (
                  <article key={detail.id || serial?.id} className="rounded-2xl border border-slate-200 bg-white p-4 shadow-sm">
                    <div className="grid gap-4 lg:grid-cols-[minmax(260px,1fr)_minmax(360px,1.3fr)] lg:items-center">
                      <div className="flex min-w-0 items-center gap-4">
                        <div className="h-20 w-20 shrink-0 overflow-hidden rounded-xl border bg-slate-50">
                          {productImage(detail) ? <img src={productImage(detail)} alt={productName(detail)} className="h-full w-full object-cover" /> : <PackageCheck className="m-auto mt-6 text-slate-300" />}
                        </div>
                        <div className="min-w-0">
                          <h3 className="truncate font-bold text-slate-800">{productName(detail)}</h3>
                          <p className="mt-1 text-xs text-slate-500">SKU: {detail.variant?.sku || '—'}</p>
                          <p className="mt-2 break-all rounded-lg bg-slate-100 px-2.5 py-1.5 font-mono text-xs font-semibold text-primary">Serial: {serial?.serialNumber || serial?.id || '—'}</p>
                        </div>
                      </div>

                      <div>
                        <div className="grid gap-2 sm:grid-cols-2">
                          <label className={`flex cursor-pointer items-center gap-3 rounded-xl border-2 p-3 transition ${decision.condition === 'INTACT' ? 'border-green-500 bg-green-50 text-green-800' : 'border-slate-200 hover:border-green-300'}`}>
                            <input type="radio" name={`condition-${serial?.id}`} checked={decision.condition === 'INTACT'} onChange={() => selectCondition(serial.id, 'INTACT')} className="accent-green-600" />
                            <span><strong className="block text-sm">Nguyên vẹn</strong><small>Sẵn sàng bán</small></span>
                          </label>
                          <label className={`flex cursor-pointer items-center gap-3 rounded-xl border-2 p-3 transition ${decision.condition === 'DAMAGED' ? 'border-red-500 bg-red-50 text-red-800' : 'border-slate-200 hover:border-red-300'}`}>
                            <input type="radio" name={`condition-${serial?.id}`} checked={decision.condition === 'DAMAGED'} onChange={() => selectCondition(serial.id, 'DAMAGED')} className="accent-red-600" />
                            <span><strong className="block text-sm">Hỏng hóc</strong><small>Báo lỗi, cách ly</small></span>
                          </label>
                        </div>
                        {decision.condition === 'DAMAGED' && (
                          <input value={decision.note || ''} onChange={(event) => updateNote(serial.id, event.target.value)} maxLength={500} placeholder="Nhập lý do hỏng hóc, ví dụ: Bị móp hộp..." className="mt-3 w-full rounded-xl border border-red-200 bg-red-50/40 px-4 py-2.5 text-sm outline-none focus:border-red-400 focus:ring-2 focus:ring-red-100" />
                        )}
                      </div>
                    </div>
                  </article>
                );
              })}
            </div>
          </div>
        )}

        <footer className="flex shrink-0 items-center justify-between gap-3 border-t bg-slate-50 px-5 py-4 sm:px-7">
          <p className="hidden text-xs text-slate-500 sm:block">Đã kiểm tra {Object.values(decisions).filter((item) => item.condition).length}/{details.length} serial</p>
          <div className="ml-auto flex gap-3">
            <button type="button" disabled={submitting} onClick={onClose} className="rounded-xl border border-slate-300 bg-white px-5 py-2.5 text-sm font-semibold text-slate-700 hover:bg-slate-100 disabled:opacity-50">Hủy</button>
            <button type="button" disabled={!canSubmit || submitting} onClick={handleSubmit} className="inline-flex items-center gap-2 rounded-xl bg-primary px-5 py-2.5 text-sm font-bold text-white shadow-sm transition hover:bg-primary/90 disabled:cursor-not-allowed disabled:opacity-40">
              {submitting ? <Loader2 size={17} className="animate-spin" /> : <CheckCircle2 size={17} />}Hoàn tất xử lý
            </button>
          </div>
        </footer>
      </section>
    </div>
  );
}
