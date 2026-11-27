import { Search, Plus } from 'lucide-react';

export default function AttributeFilter({ search, setSearch, onSearch, onAdd }) {
  return (
    <form onSubmit={onSearch} className="flex flex-1 flex-col md:flex-row gap-4 w-full xl:w-3/4 items-center justify-between">
      <div className="flex justify-center flex-1 w-full">
        <div className="relative w-full max-w-md">
          <Search className="absolute left-4 top-1/2 -translate-y-1/2 text-slate-400" size={18} />
          <input
            type="text"
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            placeholder="Tìm kiếm..."
            className="w-full pl-11 pr-4 py-2.5 border-2 border-slate-300 bg-slate-50 rounded-full focus:outline-none focus:ring-4 focus:ring-primary/10 focus:border-primary focus:bg-white transition-all text-sm font-medium text-slate-700"
          />
        </div>
      </div>
      <div className="flex flex-wrap md:flex-nowrap gap-3 shrink-0 w-full md:w-auto justify-end">
        <button
          type="button"
          onClick={onAdd}
          className="flex items-center gap-2 px-5 py-2.5 bg-primary hover:bg-slate-800 text-white font-semibold rounded-lg transition-colors shadow-sm outline-none text-sm"
        >
          <Plus size={18} />
          <span className="hidden sm:inline">Thêm mới</span>
        </button>
      </div>
    </form>
  );
}
