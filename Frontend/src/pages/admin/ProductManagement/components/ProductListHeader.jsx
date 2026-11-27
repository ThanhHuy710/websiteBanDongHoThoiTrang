import { Box } from 'lucide-react';

//hiển thị phần tiêu đề 
export default function ProductListHeader() {
  return (
    <div className="flex items-center gap-3">
      <div className="w-10 h-10 bg-gold/10 text-gold rounded-xl flex items-center justify-center">
        <Box size={20} strokeWidth={2.5} />
      </div>
      <div>
        <h2 className="text-xl font-bold text-primary">Quản lý Đồng hồ</h2>
        <p className="text-sm text-gray-500 font-sans">Quản lý đồng hồ và các biến thể</p>
      </div>
    </div>
  );
}
