import { useState, useEffect } from 'react';
import { SlidersHorizontal, X } from 'lucide-react';
import BrandService from '../../../services/BrandService';
import WatchTypeService from '../../../services/WatchTypeService';
import MovementTypeService from '../../../services/MovementTypeService';
import StyleService from '../../../services/StyleService';
import GlassMaterialService from '../../../services/GlassMaterialService';
import DialShapeService from '../../../services/DialShapeService';

const FilterChip = ({ label, isSelected, onClick }) => (
  <button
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

const ProductFilterSidebar = ({ filters, onChange, isOpen, onClose, isAccessory = false }) => {
  const [brands, setBrands] = useState([]);
  const [watchTypes, setWatchTypes] = useState([]);
  const [movementTypes, setMovementTypes] = useState([]);
  const [styles, setStyles] = useState([]);
  const [glassMaterials, setGlassMaterials] = useState([]);
  const [dialShapes, setDialShapes] = useState([]);
  const [localMinPrice, setLocalMinPrice] = useState(filters.minPrice || '');
  const [localMaxPrice, setLocalMaxPrice] = useState(filters.maxPrice || '');

  useEffect(() => {
    // Keep draft price inputs synchronized when another action clears URL filters.
    // eslint-disable-next-line react-hooks/set-state-in-effect
    setLocalMinPrice(filters.minPrice || '');
    setLocalMaxPrice(filters.maxPrice || '');
  }, [filters.minPrice, filters.maxPrice]);

  useEffect(() => {
    const fetchOptions = async () => {
      try {
        if (isAccessory) {
          const brandRes = await BrandService.getAll(0, 100);
          if (brandRes?.success) setBrands(brandRes.data?.data || []);
          return;
        }

        const [brandRes, watchTypeRes, movementTypeRes, styleRes, glassRes, dialRes] = await Promise.all([
          BrandService.getAll(0, 100),
          WatchTypeService.getAll(0, 100),
          MovementTypeService.getAll(0, 100),
          StyleService.getAll(0, 100),
          GlassMaterialService.getAll(0, 100),
          DialShapeService.getAll(0, 100)
        ]);
        if (brandRes?.success) setBrands(brandRes.data?.data || []);
        if (watchTypeRes?.success) setWatchTypes(watchTypeRes.data?.data || []);
        if (movementTypeRes?.success) setMovementTypes(movementTypeRes.data?.data || []);
        if (styleRes?.success) setStyles(styleRes.data?.data || []);
        if (glassRes?.success) setGlassMaterials(glassRes.data?.data || []);
        if (dialRes?.success) setDialShapes(dialRes.data?.data || []);
      } catch (error) {
        console.error('Error fetching filter options', error);
      }
    };
    fetchOptions();
  }, [isAccessory]);

  const handleArrayChange = (field, id) => {
    const currentArray = filters[field] || [];
    const newArray = currentArray.includes(id)
      ? currentArray.filter(item => item !== id)
      : [...currentArray, id];
    onChange({ [field]: newArray });
  };

  const applyPriceChange = () => {
    onChange({ minPrice: localMinPrice || undefined, maxPrice: localMaxPrice || undefined });
  };

  const handlePriceKeyDown = (e) => {
    if (e.key === 'Enter') applyPriceChange();
  };

  const clearFilters = () => {
    setLocalMinPrice('');
    setLocalMaxPrice('');
    onChange({ brandIds: [], watchTypeIds: [], movementTypeIds: [], styleIds: [], glassMaterialIds: [], dialShapeIds: [], minPrice: '', maxPrice: '' });
  };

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
        className={`fixed top-0 right-0 h-full w-[calc(100vw-1rem)] max-w-[380px] bg-white shadow-2xl border-l border-slate-200 z-[110] transform transition-transform duration-300 flex flex-col sm:w-[380px] ${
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
          {/* Thương hiệu */}
          <FilterSection title="Thương Hiệu">
            {brands.map(b => (
              <FilterChip
                key={b.id}
                label={b.name}
                isSelected={(filters.brandIds || []).includes(b.id)}
                onClick={() => handleArrayChange('brandIds', b.id)}
              />
            ))}
          </FilterSection>

          {/* Đối tượng */}
          {!isAccessory && <FilterSection title="Đối Tượng">
            {watchTypes.map(w => (
              <FilterChip
                key={w.id}
                label={w.name}
                isSelected={(filters.watchTypeIds || []).includes(w.id)}
                onClick={() => handleArrayChange('watchTypeIds', w.id)}
              />
            ))}
          </FilterSection>}

          {/* Kiểu dáng */}
          {!isAccessory && <FilterSection title="Kiểu Dáng">
            {styles.map(s => (
              <FilterChip
                key={s.id}
                label={s.name}
                isSelected={(filters.styleIds || []).includes(s.id)}
                onClick={() => handleArrayChange('styleIds', s.id)}
              />
            ))}
          </FilterSection>}

          {/* Chất liệu kính */}
          {!isAccessory && <FilterSection title="Chất Liệu Kính">
            {glassMaterials.map(g => (
              <FilterChip
                key={g.id}
                label={g.name}
                isSelected={(filters.glassMaterialIds || []).includes(g.id)}
                onClick={() => handleArrayChange('glassMaterialIds', g.id)}
              />
            ))}
          </FilterSection>}

          {/* Hình dáng mặt số */}
          {!isAccessory && <FilterSection title="Hình Dáng Mặt Số">
            {dialShapes.map(d => (
              <FilterChip
                key={d.id}
                label={d.name}
                isSelected={(filters.dialShapeIds || []).includes(d.id)}
                onClick={() => handleArrayChange('dialShapeIds', d.id)}
              />
            ))}
          </FilterSection>}

          {/* Loại máy */}
          {!isAccessory && <FilterSection title="Loại Máy">
            {movementTypes.map(m => (
              <FilterChip
                key={m.id}
                label={m.name}
                isSelected={(filters.movementTypeIds || []).includes(m.id)}
                onClick={() => handleArrayChange('movementTypeIds', m.id)}
              />
            ))}
          </FilterSection>}

          {/* Khoảng giá */}
          {!isAccessory && <div className="space-y-2">
            <label className="block text-sm font-sans font-semibold text-slate-700 border-b border-slate-100 pb-1">
              Khoảng Giá (VNĐ)
            </label>
            <div className="space-y-3 pt-1">
              <input
                type="number"
                placeholder="Giá thấp nhất..."
                className="w-full p-2.5 border border-gray-200 rounded-lg focus:border-primary outline-none text-sm"
                value={localMinPrice}
                onChange={(e) => setLocalMinPrice(e.target.value)}
                onBlur={applyPriceChange}
                onKeyDown={handlePriceKeyDown}
              />
              <input
                type="number"
                placeholder="Giá cao nhất..."
                className="w-full p-2.5 border border-gray-200 rounded-lg focus:border-primary outline-none text-sm"
                value={localMaxPrice}
                onChange={(e) => setLocalMaxPrice(e.target.value)}
                onBlur={applyPriceChange}
                onKeyDown={handlePriceKeyDown}
              />
              <p className="text-xs text-gray-400 italic">Nhập số và nhấn Enter để lọc</p>
            </div>
          </div>}
        </div>

        {/* Footer */}
        <div className="p-6 border-t border-slate-100 bg-white grid grid-cols-2 gap-3">
          <button
            onClick={clearFilters}
            className="bg-slate-50 border border-slate-200 text-slate-600 hover:bg-slate-100 font-bold py-2.5 rounded-lg outline-none text-sm transition-colors"
          >
            Xóa bộ lọc
          </button>
          <button
            onClick={onClose}
            className="bg-primary text-white font-bold py-2.5 rounded-lg hover:bg-opacity-90 shadow-md outline-none text-sm transition-colors"
          >
            Thu gọn
          </button>
        </div>
      </div>
    </>
  );
};

export default ProductFilterSidebar;
