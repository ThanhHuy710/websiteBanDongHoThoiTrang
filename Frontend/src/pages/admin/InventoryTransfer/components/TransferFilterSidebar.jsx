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

export default function TransferFilterSidebar({ 
  filters, 
  setFilters,
  isOpen,
  onClose,
  clearFilters,
  setPage
}) {
  const statuses = [
    { id: 'PENDING', name: 'Chờ duyệt' },
    { id: 'APPROVED', name: 'Đã duyệt' },
    { id: 'IN_TRANSIT', name: 'Đang chuyển' },
    { id: 'COMPLETED', name: 'Đã nhận' },
    { id: 'CANCELLED', name: 'Đã hủy' }
  ];

  const sortOptions = [
    { id: 'DESC', name: 'Mới nhất trước (Giảm dần)' },
    { id: 'ASC', name: 'Cũ nhất trước (Tăng dần)' }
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

        {/* Scrollable Content */}
        <div className="flex-1 overflow-y-auto p-6 space-y-8 custom-scrollbar">
          
          {/* Sắp xếp Ngày tạo */}
          <FilterSection title="Sắp xếp Ngày tạo">
            {sortOptions.map(sort => (
              <FilterChip
                key={sort.id}
                label={sort.name}
                isSelected={filters.sortDirection === sort.id}
                onClick={() => {
                  setFilters({ ...filters, sortDirection: sort.id });
                  setPage(0);
                }}
              />
            ))}
          </FilterSection>

          {/* Trạng thái */}
          <FilterSection title="Trạng Thái">
            {statuses.map(status => (
              <FilterChip
                key={status.id}
                label={status.name}
                isSelected={filters.status === status.id}
                onClick={() => {
                  setFilters({ ...filters, status: filters.status === status.id ? '' : status.id });
                  setPage(0);
                }}
              />
            ))}
          </FilterSection>
        </div>

        {/* Footer Actions */}
        <div className="p-4 border-t border-slate-100 bg-slate-50 flex gap-3 shrink-0">
          <button
            onClick={() => {
              clearFilters();
              onClose();
            }}
            className="flex-1 py-2.5 bg-white border border-slate-200 text-slate-700 rounded-lg font-semibold text-sm hover:bg-slate-50 transition-colors"
          >
            Xóa bộ lọc
          </button>
          <button
            onClick={onClose}
            className="flex-1 py-2.5 bg-primary text-white rounded-lg font-semibold text-sm hover:bg-slate-800 shadow-sm transition-colors"
          >
            Áp dụng
          </button>
        </div>
      </div>
    </>
  );
}
