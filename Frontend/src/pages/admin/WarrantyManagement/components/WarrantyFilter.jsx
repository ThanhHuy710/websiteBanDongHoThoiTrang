import { SlidersHorizontal, X } from 'lucide-react';

const FilterChip = ({ label, isSelected, onClick }) => (
  <button
    type="button"
    onClick={onClick}
    className={`px-3 py-1.5 border rounded-lg text-sm font-sans transition-all flex items-center outline-none ${
      isSelected
        ? 'bg-primary text-white border-primary shadow-md font-bold'
        : 'bg-white text-slate-600 border-slate-200 hover:bg-slate-50 font-medium'
    }`}
  >
    {label}
  </button>
);

const FilterSection = ({ title, children }) => (
  <div className="space-y-2">
    <label className="block text-sm font-sans font-semibold text-slate-700 border-b border-slate-100 pb-1">
      {title}
    </label>
    <div className="flex flex-wrap gap-2 pt-1">{children}</div>
  </div>
);

export default function WarrantyFilter({ 
  filters, 
  handleFilterChange, 
  isOpen,
  onClose,
  clearFilters
}) {
  const STATUS_META = {
    '': { label: 'Tất cả' },
    PENDING: { label: 'Chờ duyệt' },
    APPROVED_WAITING_SEND: { label: 'Chờ gửi máy' },
    RECEIVING: { label: 'Đã nhận máy' },
    FIXING: { label: 'Đang sửa chữa' },
    COMPLETED: { label: 'Đã hoàn thành' },
    REJECTED: { label: 'Đã từ chối' },
  };

  const SORTS = [
    { value: 'DESC', label: 'Mới nhất' },
    { value: 'ASC', label: 'Cũ nhất' }
  ];

  return (
    <>
      {/* Backdrop */}
      {isOpen && (
        <div 
          className="fixed inset-0 bg-black/20 z-[100] transition-opacity"
          onClick={onClose}
        />
      )}

      {/* Slide Panel */}
      <div
        className={`fixed top-0 right-0 h-full w-[380px] bg-white shadow-2xl border-l border-slate-200 z-[110] transform transition-transform duration-300 flex flex-col ${
          isOpen ? 'translate-x-0' : 'translate-x-full'
        }`}
      >
        {/* Header */}
        <div className="px-6 py-5 border-b border-slate-100 flex justify-between items-center bg-slate-50">
          <h2 className="text-base font-bold text-slate-800 flex items-center gap-2">
            <SlidersHorizontal size={20} className="text-primary" /> Bộ lọc Nâng Cao
          </h2>
          <button
            onClick={onClose}
            className="p-1.5 text-slate-400 hover:text-red-500 hover:bg-red-50 rounded-lg outline-none transition-colors"
          >
            <X size={20} />
          </button>
        </div>

        {/* Content */}
        <div className="flex-1 overflow-y-auto px-6 py-6 space-y-8">
          <FilterSection title="Trạng thái xử lý">
            {Object.entries(STATUS_META).map(([value, meta]) => (
              <FilterChip
                key={value}
                label={meta.label}
                isSelected={filters.status === value}
                onClick={() => handleFilterChange('status', value)}
              />
            ))}
          </FilterSection>

          <FilterSection title="Sắp xếp theo thời gian">
            {SORTS.map((sort) => (
              <FilterChip
                key={sort.value}
                label={sort.label}
                isSelected={filters.sortDir === sort.value}
                onClick={() => handleFilterChange('sortDir', sort.value)}
              />
            ))}
          </FilterSection>
        </div>

        {/* Footer Actions */}
        <div className="p-4 border-t border-slate-100 bg-slate-50 flex gap-3 shadow-[0_-4px_6px_-1px_rgba(0,0,0,0.05)]">
          <button
            onClick={clearFilters}
            className="flex-1 py-2.5 px-4 bg-white border-2 border-slate-200 text-slate-700 rounded-xl hover:bg-slate-50 hover:border-slate-300 transition-all font-semibold outline-none"
          >
            Xóa Lọc
          </button>
          <button
            onClick={onClose}
            className="flex-1 py-2.5 px-4 bg-primary text-white rounded-xl hover:bg-primary/90 shadow-md shadow-primary/20 transition-all font-semibold outline-none"
          >
            Áp dụng & Đóng
          </button>
        </div>
      </div>
    </>
  );
}
