import { RotateCw, TabletSmartphone } from 'lucide-react';

export default function OrientationGuard({ children }) {
  return (
    <>
      <div
        role="status"
        aria-live="polite"
        className="fixed inset-0 z-[9999] hidden flex-col items-center justify-center bg-slate-950 px-6 text-center text-white max-lg:[@media(orientation:portrait)]:flex"
      >
        <div className="rounded-full border border-amber-300/40 bg-amber-300/10 p-5 text-amber-300">
          <TabletSmartphone size={54} strokeWidth={1.5} />
        </div>
        <RotateCw className="mt-5 animate-pulse text-amber-300" size={30} />
        <h1 className="mt-5 text-xl font-bold sm:text-2xl">Vui lòng xoay ngang thiết bị</h1>
        <p className="mt-3 max-w-md text-sm leading-6 text-slate-300 sm:text-base">
          Vui lòng xoay ngang thiết bị để trải nghiệm trang quản trị tốt nhất.
        </p>
      </div>
      <div className="h-full max-lg:[@media(orientation:portrait)]:hidden">{children}</div>
    </>
  );
}
