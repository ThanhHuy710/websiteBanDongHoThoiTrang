import { useEffect } from 'react';
import { Link } from 'react-router-dom';
import {
  ArrowRight,
  BatteryCharging,
  Building2,
  CheckCircle2,
  CircleDollarSign,
  Clock3,
  PackageCheck,
  ShieldCheck,
  Sparkles,
  Wrench,
} from 'lucide-react';

const PRIVILEGE_SERVICES = [
  {
    icon: BatteryCharging,
    title: 'Thay pin trọn đời',
    freePeriod: 'Miễn phí trọn đời',
    afterPeriod: 'Không thu phí dịch vụ thay pin',
    description:
      'Áp dụng cho tất cả sản phẩm thuộc danh mục Đồng hồ. Kỹ thuật viên sẽ kiểm tra cấu tạo thực tế trước khi thực hiện vì một số mẫu đồng hồ không sử dụng pin.',
  },
  {
    icon: Wrench,
    title: 'Lau dầu',
    freePeriod: 'Miễn phí trong 12 tháng đầu',
    afterPeriod: '400.000 ₫ sau 12 tháng',
    description:
      'Thời gian ưu đãi được tính từ ngày kích hoạt bảo hành điện tử. Sau thời hạn miễn phí, hệ thống áp dụng mức phí cố định.',
  },
  {
    icon: Sparkles,
    title: 'Đánh bóng',
    freePeriod: 'Miễn phí trong 12 tháng đầu',
    afterPeriod: '150.000 ₫ sau 12 tháng',
    description:
      'Áp dụng cho sản phẩm thuộc danh mục Đồng hồ. Tình trạng thực tế của sản phẩm được ghi nhận khi chi nhánh tiếp nhận máy.',
  },
];

const PROCESS_STEPS = [
  {
    status: 'PENDING',
    title: 'Chờ duyệt',
    description: 'Khách hàng chọn thẻ bảo hành, loại dịch vụ, mô tả lỗi và gửi hình ảnh minh chứng.',
  },
  {
    status: 'APPROVED_WAITING_SEND',
    title: 'Chờ gửi máy',
    description: 'Yêu cầu được duyệt và khách hàng nhận hướng dẫn gửi máy đến đúng chi nhánh tiếp nhận.',
  },
  {
    status: 'RECEIVING',
    title: 'Đã nhận máy',
    description: 'Chi nhánh xác nhận đã nhận sản phẩm và kiểm tra tình trạng vật lý ban đầu.',
  },
  {
    status: 'FIXING',
    title: 'Đang xử lý',
    description: 'Chi nhánh thực hiện dịch vụ đặc quyền hoặc chuyển sản phẩm đến hãng theo loại yêu cầu.',
  },
  {
    status: 'COMPLETED',
    title: 'Hoàn tất',
    description: 'Kết quả xử lý và mã vận đơn gửi trả được cập nhật trong Lịch Sử Bảo hành.',
  },
];

const WarrantyPolicyPage = () => {
  useEffect(() => {
    const previousTitle = document.title;
    document.title = 'Chính sách bảo hành | WatchStore';
    return () => {
      document.title = previousTitle;
    };
  }, []);

  return (
    <main className="min-h-screen bg-slate-100 text-slate-800 dark:bg-slate-950 dark:text-slate-100">
      <section className="relative overflow-hidden bg-gradient-to-br from-slate-950 via-teal-900 to-emerald-900 px-4 py-16 text-white sm:py-20 lg:py-24">
        <div className="absolute -right-20 -top-20 h-72 w-72 rounded-full bg-amber-300/15 blur-3xl" />
        <div className="absolute -bottom-28 -left-20 h-80 w-80 rounded-full bg-cyan-300/15 blur-3xl" />

        <div className="container relative mx-auto max-w-6xl">
          <div className="max-w-3xl">
            <div className="mb-5 inline-flex items-center gap-2 rounded-full border border-gold/40 bg-gold/10 px-4 py-2 text-sm font-semibold text-gold">
              <ShieldCheck size={18} /> WatchStore Care
            </div>
            <h1 className="text-3xl font-bold leading-tight sm:text-4xl lg:text-5xl">
              Chính sách bảo hành và dịch vụ đặc quyền
            </h1>
            <p className="mt-5 max-w-2xl text-base leading-7 text-slate-300 sm:text-lg">
              Quyền lợi rõ ràng, chi phí minh bạch và tiến độ được cập nhật trực tuyến trong suốt quá trình tiếp nhận sản phẩm.
            </p>
            <div className="mt-8 flex flex-col gap-3 sm:flex-row">
              <Link
                to="/kiem-tra-bao-hanh"
                className="inline-flex items-center justify-center gap-2 rounded-xl bg-gold px-5 py-3 font-bold text-primary transition hover:bg-amber-300"
              >
                Kiểm tra bảo hành <ArrowRight size={18} />
              </Link>
              <Link
                to="/profile/warranties"
                className="inline-flex items-center justify-center gap-2 rounded-xl border border-white/25 bg-white/10 px-5 py-3 font-bold text-white transition hover:bg-white/15"
              >
                Lịch Sử Bảo hành
              </Link>
            </div>
          </div>
        </div>
      </section>

      <div className="container mx-auto max-w-6xl space-y-12 px-4 py-12 sm:py-16">
        <section className="grid gap-5 md:grid-cols-3">
          {PRIVILEGE_SERVICES.map((service) => {
            const Icon = service.icon;
            return (
              <article
                key={service.title}
                className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm transition hover:-translate-y-1 hover:shadow-lg dark:border-slate-800 dark:bg-slate-900"
              >
                <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-amber-50 text-amber-600 dark:bg-amber-400/10 dark:text-gold">
                  <Icon size={24} />
                </div>
                <h2 className="mt-5 text-xl font-bold text-primary dark:text-white">{service.title}</h2>
                <div className="mt-4 space-y-2 text-sm">
                  <p className="flex items-center gap-2 font-semibold text-emerald-700 dark:text-emerald-400">
                    <CheckCircle2 size={16} /> {service.freePeriod}
                  </p>
                  <p className="flex items-center gap-2 font-semibold text-amber-700 dark:text-amber-300">
                    <CircleDollarSign size={16} /> {service.afterPeriod}
                  </p>
                </div>
                <p className="mt-4 text-sm leading-6 text-slate-600 dark:text-slate-300">
                  {service.description}
                </p>
              </article>
            );
          })}
        </section>

        <section className="grid overflow-hidden rounded-2xl border border-slate-200 bg-white shadow-sm dark:border-slate-800 dark:bg-slate-900 lg:grid-cols-[0.9fr_1.1fr]">
          <div className="bg-slate-900 p-7 text-white sm:p-9">
            <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-gold/15 text-gold">
              <Building2 size={25} />
            </div>
            <h2 className="mt-5 text-2xl font-bold">Bảo hành chính hãng</h2>
            <p className="mt-4 leading-7 text-slate-300">
              Yêu cầu sửa chữa thông thường không được xử lý như dịch vụ sửa chữa nội bộ. WatchStore tiếp nhận và chuyển sản phẩm đến hãng theo chính sách của từng sản phẩm.
            </p>
          </div>

          <div className="space-y-5 p-7 sm:p-9">
            <div className="flex gap-3">
              <Clock3 className="mt-0.5 shrink-0 text-gold" size={21} />
              <div>
                <h3 className="font-bold text-primary dark:text-white">Thời hạn theo từng sản phẩm</h3>
                <p className="mt-1 text-sm leading-6 text-slate-600 dark:text-slate-300">
                  Thời hạn bảo hành chính hãng căn cứ vào số tháng bảo hành được công bố tại trang chi tiết sản phẩm và thẻ bảo hành điện tử đã kích hoạt.
                </p>
              </div>
            </div>
            <div className="flex gap-3">
              <PackageCheck className="mt-0.5 shrink-0 text-gold" size={21} />
              <div>
                <h3 className="font-bold text-primary dark:text-white">WatchStore hỗ trợ gửi đến hãng</h3>
                <p className="mt-1 text-sm leading-6 text-slate-600 dark:text-slate-300">
                  Nhân viên không tự đặt chi phí sửa chữa thông thường. Kết quả kiểm tra và phương án của hãng sẽ được cập nhật cho khách hàng theo tiến độ phiếu.
                </p>
              </div>
            </div>
          </div>
        </section>

        <section>
          <div className="mb-7 text-center">
            <p className="text-sm font-bold uppercase tracking-[0.22em] text-amber-600 dark:text-gold">Quy trình trực tuyến</p>
            <h2 className="mt-2 text-2xl font-bold text-primary dark:text-white sm:text-3xl">Theo dõi tiến độ qua 5 bước</h2>
          </div>

          <div className="grid gap-4 lg:grid-cols-5">
            {PROCESS_STEPS.map((step, index) => (
              <article
                key={step.status}
                className="relative rounded-2xl border border-slate-200 bg-white p-5 shadow-sm dark:border-slate-800 dark:bg-slate-900"
              >
                <div className="flex items-center justify-between">
                  <span className="flex h-9 w-9 items-center justify-center rounded-full bg-primary text-sm font-bold text-gold dark:bg-slate-800">
                    {index + 1}
                  </span>
                  <span className="text-[10px] font-semibold text-slate-400">{step.status}</span>
                </div>
                <h3 className="mt-4 font-bold text-primary dark:text-white">{step.title}</h3>
                <p className="mt-2 text-sm leading-6 text-slate-600 dark:text-slate-300">{step.description}</p>
              </article>
            ))}
          </div>

          <p className="mt-4 rounded-xl border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700 dark:border-red-900/60 dark:bg-red-950/40 dark:text-red-300">
            Nếu yêu cầu không đủ điều kiện, trạng thái sẽ chuyển sang <strong>REJECTED – Đã từ chối</strong> và lý do được hiển thị trong chi tiết phiếu.
          </p>
        </section>

        <section className="grid gap-6 lg:grid-cols-2">
          <article className="rounded-2xl border border-slate-200 bg-white p-7 shadow-sm dark:border-slate-800 dark:bg-slate-900">
            <h2 className="text-xl font-bold text-primary dark:text-white">Điều kiện và phạm vi áp dụng</h2>
            <ul className="mt-5 space-y-4 text-sm leading-6 text-slate-600 dark:text-slate-300">
              <li className="flex gap-3"><CheckCircle2 className="mt-0.5 shrink-0 text-emerald-600" size={18} />Dịch vụ thay pin, lau dầu và đánh bóng chỉ áp dụng cho sản phẩm thuộc danh mục Đồng hồ.</li>
              <li className="flex gap-3"><CheckCircle2 className="mt-0.5 shrink-0 text-emerald-600" size={18} />Phụ kiện không thuộc phạm vi của ba dịch vụ đặc quyền nêu trên.</li>
              <li className="flex gap-3"><CheckCircle2 className="mt-0.5 shrink-0 text-emerald-600" size={18} />Sản phẩm cần có serial và thẻ bảo hành điện tử hợp lệ trong hệ thống WatchStore.</li>
              <li className="flex gap-3"><CheckCircle2 className="mt-0.5 shrink-0 text-emerald-600" size={18} />Mốc 12 tháng được tính từ ngày kích hoạt ghi nhận trên thẻ bảo hành điện tử.</li>
            </ul>
          </article>

          <article className="rounded-2xl border border-slate-200 bg-white p-7 shadow-sm dark:border-slate-800 dark:bg-slate-900">
            <h2 className="text-xl font-bold text-primary dark:text-white">Tiếp nhận tại đúng chi nhánh</h2>
            <p className="mt-5 text-sm leading-6 text-slate-600 dark:text-slate-300">
              Yêu cầu được chuyển đến chi nhánh đã bán serial của sản phẩm. Sau khi phiếu được duyệt, khách hàng nhận email có tên, địa chỉ và số điện thoại chi nhánh tiếp nhận.
            </p>
            <div className="mt-5 rounded-xl border border-amber-200 bg-amber-50 p-4 text-sm leading-6 text-amber-800 dark:border-amber-800/60 dark:bg-amber-950/30 dark:text-amber-200">
              Khách hàng vui lòng đóng gói đồng hồ chắc chắn, chèn vật liệu chống sốc và ghi rõ mã phiếu bên ngoài kiện hàng trước khi gửi.
            </div>
          </article>
        </section>

        <section className="rounded-2xl bg-primary p-7 text-white shadow-xl sm:p-9">
          <div className="flex flex-col items-start justify-between gap-6 md:flex-row md:items-center">
            <div>
              <h2 className="text-2xl font-bold">Bạn cần gửi yêu cầu bảo hành?</h2>
              <p className="mt-2 max-w-2xl text-sm leading-6 text-slate-300">
                Đăng nhập, chọn đúng thẻ bảo hành điện tử và cung cấp mô tả cùng hình ảnh rõ ràng để chi nhánh có thể duyệt yêu cầu nhanh hơn.
              </p>
            </div>
            <Link
              to="/kiem-tra-bao-hanh"
              className="inline-flex shrink-0 items-center gap-2 rounded-xl bg-gold px-5 py-3 font-bold text-primary transition hover:bg-amber-300"
            >
              Tạo yêu cầu <ArrowRight size={18} />
            </Link>
          </div>
        </section>
      </div>
    </main>
  );
};

export default WarrantyPolicyPage;
