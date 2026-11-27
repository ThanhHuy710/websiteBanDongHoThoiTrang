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

export default function ReviewFilterSidebar({ 
  filters, 
  handleFilterChange, 
  isOpen,
  onClose,
  clearFilters
}) {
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
            type="button"
            onClick={onClose}
            className="p-1.5 text-slate-400 hover:text-red-500 hover:bg-red-50 rounded-lg outline-none transition-colors"
          >
            <X size={20} />
          </button>
        </div>

        {/* Scrollable Content */}
        <div className="flex-1 overflow-y-auto p-6 space-y-8 custom-scrollbar">
          {/* Đánh giá */}
          <FilterSection title="Đánh Giá">
            {[5, 4, 3, 2, 1].map((star) => (
              <FilterChip
                key={star}
                label={`${star} Sao`}
                isSelected={filters.rating === star}
                onClick={() => handleFilterChange('rating', filters.rating === star ? '' : star)}
              />
            ))}
          </FilterSection>

          {/* Sắp xếp */}
          <FilterSection title="Sắp Xếp (Ngày Đăng)">
            <FilterChip
              label="Mới nhất"
              isSelected={filters.sortDirection === 'desc'}
              onClick={() => handleFilterChange('sortDirection', 'desc')}
            />
            <FilterChip
              label="Cũ nhất"
              isSelected={filters.sortDirection === 'asc'}
              onClick={() => handleFilterChange('sortDirection', 'asc')}
            />
          </FilterSection>
        </div>

        {/* Footer */}
        <div className="p-6 border-t border-slate-100 bg-white grid grid-cols-2 gap-3">
          <button
            type="button"
            onClick={clearFilters}
            className="bg-slate-50 border border-slate-200 text-slate-600 hover:bg-slate-100 font-bold py-2.5 rounded-lg outline-none text-sm transition-colors"
          >
            Xóa bộ lọc
          </button>
          <button
            type="button"
            onClick={onClose}
            className="bg-primary text-white font-bold py-2.5 rounded-lg hover:bg-opacity-90 shadow-md outline-none text-sm transition-colors"
          >
            Thu gọn
          </button>
        </div>
      </div>
    </>
  );
}
