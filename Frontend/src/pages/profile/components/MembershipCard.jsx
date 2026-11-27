import { Crown, Gift, Truck } from 'lucide-react';

const formatMoney = (value) =>
  new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(Number(value || 0));

export default function MembershipCard({ rank, totalSpent }) {
  return (
    <section className="mb-6 overflow-hidden rounded-2xl bg-gradient-to-r from-slate-900 via-slate-800 to-primary p-5 text-white shadow-lg">
      <div className="flex flex-col justify-between gap-4 sm:flex-row sm:items-center">
        <div className="flex items-center gap-4">
          <div className="rounded-full bg-gold/20 p-3 text-gold"><Crown size={28} /></div>
          <div>
            <p className="text-xs font-semibold uppercase tracking-[0.18em] text-slate-300">Hạng thành viên hiện tại</p>
            <h2 className="mt-1 text-2xl font-bold text-gold">{rank?.name || 'Thành viên'}</h2>
          </div>
        </div>
        <div className="sm:text-right">
          <p className="text-sm text-slate-300">Tổng chi tiêu tích lũy</p>
          <p className="mt-1 text-xl font-bold">{formatMoney(totalSpent)}</p>
        </div>
      </div>
      {rank && (
        <div className="mt-5 grid gap-3 border-t border-white/10 pt-4 sm:grid-cols-2">
          <div className="flex items-center gap-2 text-sm"><Gift size={17} className="text-gold" />Giảm tự động {Number(rank.discountPercent || 0).toLocaleString('vi-VN')}% mỗi đơn</div>
          <div className="flex items-center gap-2 text-sm"><Truck size={17} className="text-gold" />{rank.isFreeShipping ? 'Được miễn phí vận chuyển' : 'Phí vận chuyển theo khu vực'}</div>
        </div>
      )}
    </section>
  );
}
