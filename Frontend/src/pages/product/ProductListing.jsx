import { useState, useEffect } from 'react';
import { useProductListing } from './hooks/useProductListing';
import ProductCard from '../../components/ui/ProductCard';
import ProductFilterSidebar from './components/ProductFilterSidebar';
import { Search, ChevronLeft, ChevronRight, SlidersHorizontal, X } from 'lucide-react';

const ACCESSORY_CATEGORY_ID =
  import.meta.env.VITE_ACCESSORY_CATEGORY_ID ||
  '86ba938a-9b26-4c4f-99ef-ee44e24f7ad0';

const ProductListing = () => {
  const {
    data,
    isLoading,
    totalPages,
    totalElements,
    currentPage,
    keyword,
    categoryId,
    brandIds,
    watchTypeIds,
    movementTypeIds,
    styleIds,
    glassMaterialIds,
    dialShapeIds,
    minPrice,
    maxPrice,
    updateParams,
    handlePageChange
  } = useProductListing();

  const [localKeyword, setLocalKeyword] = useState(keyword || '');
  const [isFilterOpen, setIsFilterOpen] = useState(false);
  const isAccessoryCategory = categoryId === ACCESSORY_CATEGORY_ID;

  useEffect(() => {
    // eslint-disable-next-line react-hooks/set-state-in-effect
    setLocalKeyword(keyword || '');
  }, [keyword]);

  const handleSearchSubmit = (e) => {
    if (e) e.preventDefault();
    updateParams({ keyword: localKeyword });
  };

  const onPageClick = (pageIndex) => {
    handlePageChange(pageIndex);
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  // Count active filters for badge
  const activeFilterCount =
    (brandIds?.length || 0) +
    (isAccessoryCategory
      ? 0
      : (watchTypeIds?.length || 0) +
        (movementTypeIds?.length || 0) +
        (styleIds?.length || 0) +
        (glassMaterialIds?.length || 0) +
        (dialShapeIds?.length || 0) +
        (minPrice ? 1 : 0) +
        (maxPrice ? 1 : 0));

  const renderSkeletons = () =>
    Array(8).fill(0).map((_, index) => (
      <div key={index} className="rounded-luxury border border-gray-100 overflow-hidden shadow-sm animate-pulse">
        <div className="bg-gray-200 aspect-[3/4] w-full"></div>
        <div className="p-4 space-y-3">
          <div className="h-4 bg-gray-200 rounded w-1/3"></div>
          <div className="h-5 bg-gray-200 rounded w-3/4"></div>
          <div className="h-5 bg-gray-200 rounded w-1/2"></div>
        </div>
      </div>
    ));

  return (
    <div className="bg-slate-50 min-h-screen py-10 font-sans">
      <div className="container mx-auto px-4 max-w-7xl">

        {/* Header Section */}
        <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center mb-8 gap-4">
          <h1 className="text-3xl font-bold text-primary">Tìm Kiếm Nâng Cao</h1>
          <div className="flex items-center gap-3 w-full sm:w-auto">
            {/* Search */}
            <form onSubmit={handleSearchSubmit} className="relative flex-1 sm:w-80">
              <input
                type="text"
                placeholder="Tìm kiếm mẫu đồng hồ..."
                className="w-full pl-4 pr-10 py-2.5 rounded-luxury border border-gray-200 focus:outline-none focus:border-gold focus:ring-1 focus:ring-gold transition-colors"
                value={localKeyword}
                onChange={(e) => setLocalKeyword(e.target.value)}
              />
              <button type="submit" className="absolute right-3 top-1/2 -translate-y-1/2 text-gray-400 hover:text-gold transition-colors">
                <Search size={20} />
              </button>
            </form>



            {/* Filter Toggle Button */}
            <button
              onClick={() => setIsFilterOpen(true)}
              className="relative flex items-center gap-2 px-4 py-2.5 bg-white border border-gray-200 rounded-luxury hover:border-gold hover:text-gold transition-colors text-sm font-medium text-gray-600 whitespace-nowrap shadow-sm"
            >
              <SlidersHorizontal size={18} />
              <span className="hidden sm:inline">Bộ lọc</span>
              {activeFilterCount > 0 && (
                <span className="absolute -top-2 -right-2 w-5 h-5 bg-primary text-white text-[10px] font-bold rounded-full flex items-center justify-center">
                  {activeFilterCount}
                </span>
              )}
            </button>
          </div>
        </div>

        {/* Active filter tags */}
        {activeFilterCount > 0 && (
          <div className="flex items-center gap-2 mb-6 flex-wrap">
            <span className="text-xs text-gray-500 font-medium">Đang lọc:</span>
            {!isAccessoryCategory && watchTypeIds?.map(id => (
              <span key={`watch-${id}`} className="inline-flex items-center gap-1 px-2.5 py-1 bg-primary/10 text-primary text-xs rounded-full font-medium">
                Loại: {id}
                <button onClick={() => updateParams({ watchTypeIds: watchTypeIds.filter(x => x !== id) })}>
                  <X size={12} />
                </button>
              </span>
            ))}
            {brandIds?.map(id => (
              <span key={`brand-${id}`} className="inline-flex items-center gap-1 px-2.5 py-1 bg-gold/10 text-gold text-xs rounded-full font-medium">
                Hãng: {id}
                <button onClick={() => updateParams({ brandIds: brandIds.filter(x => x !== id) })}>
                  <X size={12} />
                </button>
              </span>
            ))}
            {!isAccessoryCategory && styleIds?.map(id => (
              <span key={`style-${id}`} className="inline-flex items-center gap-1 px-2.5 py-1 bg-slate-200 text-slate-700 text-xs rounded-full font-medium">
                Kiểu dáng: {id}
                <button onClick={() => updateParams({ styleIds: styleIds.filter(x => x !== id) })}>
                  <X size={12} />
                </button>
              </span>
            ))}
            {!isAccessoryCategory && glassMaterialIds?.map(id => (
              <span key={`glass-${id}`} className="inline-flex items-center gap-1 px-2.5 py-1 bg-slate-200 text-slate-700 text-xs rounded-full font-medium">
                Kính: {id}
                <button onClick={() => updateParams({ glassMaterialIds: glassMaterialIds.filter(x => x !== id) })}>
                  <X size={12} />
                </button>
              </span>
            ))}
            {!isAccessoryCategory && dialShapeIds?.map(id => (
              <span key={`dial-${id}`} className="inline-flex items-center gap-1 px-2.5 py-1 bg-slate-200 text-slate-700 text-xs rounded-full font-medium">
                Mặt: {id}
                <button onClick={() => updateParams({ dialShapeIds: dialShapeIds.filter(x => x !== id) })}>
                  <X size={12} />
                </button>
              </span>
            ))}
            <button
              onClick={() => updateParams({ brandIds: [], watchTypeIds: [], movementTypeIds: [], styleIds: [], glassMaterialIds: [], dialShapeIds: [], minPrice: '', maxPrice: '' })}
              className="text-xs text-red-500 hover:underline ml-1"
            >
              Xóa tất cả
            </button>
          </div>
        )}

        {/* Result count */}
        <div className="mb-6 text-sm text-gray-500">
          Tìm thấy <span className="font-semibold text-primary">{totalElements}</span> sản phẩm phù hợp
        </div>

        {/* Product Grid - full width */}
        <div className="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-4 xl:grid-cols-5 gap-4 md:gap-6">
          {isLoading ? (
            renderSkeletons()
          ) : data.length > 0 ? (
            data.map((product) => (
              <ProductCard key={product.id} product={product} />
            ))
          ) : (
            <div className="col-span-full py-20 text-center bg-white rounded-luxury border border-gray-100 shadow-sm">
              <p className="text-gray-500 text-lg">Không tìm thấy sản phẩm nào phù hợp.</p>
              <button
                onClick={() => {
                  setLocalKeyword('');
                  updateParams({ keyword: '', categoryId: '', brandIds: [], watchTypeIds: [], movementTypeIds: [], minPrice: '', maxPrice: '' });
                }}
                className="mt-4 px-6 py-2 bg-primary text-white rounded-luxury hover:bg-opacity-90 transition-colors"
              >
                Xóa tất cả bộ lọc
              </button>
            </div>
          )}
        </div>

        {/* Pagination */}
        {!isLoading && totalPages > 1 && (
          <div className="mt-12 flex justify-center items-center space-x-2">
            <button
              onClick={() => onPageClick(currentPage - 1)}
              disabled={currentPage === 0}
              className="p-2 border border-gray-200 rounded-full hover:bg-gray-50 disabled:opacity-50 transition-colors text-primary"
            >
              <ChevronLeft size={20} />
            </button>

            {Array.from({ length: totalPages }).map((_, idx) => (
              <button
                key={idx}
                onClick={() => onPageClick(idx)}
                className={`w-10 h-10 rounded-full text-sm font-medium transition-colors ${currentPage === idx
                    ? 'bg-gold text-white border border-gold'
                    : 'border border-gray-200 text-gray-600 hover:border-gold hover:text-gold'
                  }`}
              >
                {idx + 1}
              </button>
            ))}

            <button
              onClick={() => onPageClick(currentPage + 1)}
              disabled={currentPage === totalPages - 1}
              className="p-2 border border-gray-200 rounded-full hover:bg-gray-50 disabled:opacity-50 transition-colors text-primary"
            >
              <ChevronRight size={20} />
            </button>
          </div>
        )}
      </div>

      {/* Slide-in Filter Panel */}
      <ProductFilterSidebar
        filters={{ brandIds, watchTypeIds, movementTypeIds, styleIds, glassMaterialIds, dialShapeIds, minPrice, maxPrice }}
        onChange={updateParams}
        isOpen={isFilterOpen}
        onClose={() => setIsFilterOpen(false)}
        isAccessory={isAccessoryCategory}
      />
    </div>
  );
};

export default ProductListing;
