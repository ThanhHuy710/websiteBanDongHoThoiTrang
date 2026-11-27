import { Loader2 } from 'lucide-react';

export default function LoadingSpinner({ text = 'Đang tải...', className = '' }) {
  return (
    <div className={`fixed inset-0 flex flex-col items-center justify-center bg-white/80 backdrop-blur-sm z-50 ${className}`}>
      <Loader2 className="w-10 h-10 text-primary animate-spin mb-4" />
      {text && <p className="text-primary font-medium font-sans animate-pulse">{text}</p>}
    </div>
  );
}
