import { useState, useEffect } from 'react';
import ProductCard from '../../components/ui/ProductCard';
import ProductService from '../../services/ProductService';
import BrandService from '../../services/BrandService';
import WatchTypeService from '../../services/WatchTypeService';
import MovementTypeService from '../../services/MovementTypeService';
import StyleService from '../../services/StyleService';
import GlassMaterialService from '../../services/GlassMaterialService';
import DialShapeService from '../../services/DialShapeService';
import { Search, ChevronLeft, ChevronRight, SlidersHorizontal } from 'lucide-react';
import toast from 'react-hot-toast';

const SearchPage = () => {
  const [filters, setFilters] = useState({
    keyword: '',
    brandId: '',
    watchTypeId: '',
    movementTypeId: '',
    styleId: '',
    glassMaterialId: '',
    dialShapeId: '',
    minPrice: '',
    maxPrice: ''
  });

  const [products, setProducts] = useState([]);
  const [isLoading, setIsLoading] = useState(false);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [currentPage, setCurrentPage] = useState(0);

  // Filter options
  const [brands, setBrands] = useState([]);
  const [watchTypes, setWatchTypes] = useState([]);
  const [movementTypes, setMovementTypes] = useState([]);
  const [styles, setStyles] = useState([]);
  const [glassMaterials, setGlassMaterials] = useState([]);
  const [dialShapes, setDialShapes] = useState([]);

  useEffect(() => {
    // Fetch filter options once
    const fetchOptions = async () => {
      try {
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
        console.error("Error fetching filter options", error);
      }
    };
    fetchOptions();
    // Initial search intentionally runs only once with the default filters.
    // eslint-disable-next-line react-hooks/immutability
    handleSearch(0); // Optional: Initial load empty search
  // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const handleFilterChange = (field, value) => {
    setFilters(prev => ({ ...prev, [field]: value }));
  };

  const handleSearch = async (page = 0) => {
    setIsLoading(true);
    try {
      const params = {
        keyword: filters.keyword || undefined,
        brandIds: filters.brandId ? [filters.brandId] : undefined,
        watchTypeIds: filters.watchTypeId ? [filters.watchTypeId] : undefined,
        movementTypeIds: filters.movementTypeId ? [filters.movementTypeId] : undefined,
        styleIds: filters.styleId ? [filters.styleId] : undefined,
        glassMaterialIds: filters.glassMaterialId ? [filters.glassMaterialId] : undefined,
        dialShapeIds: filters.dialShapeId ? [filters.dialShapeId] : undefined,
        minPrice: filters.minPrice || undefined,
        maxPrice: filters.maxPrice || undefined,
        page,
        size: 12
      };

      const response = await ProductService.searchAdvanced(params);
      if (response && response.success) {
        const pageResult = response.data;
        setProducts(pageResult.data || []);
        setTotalPages(pageResult.totalPages || 0);
        setTotalElements(pageResult.totalElements || 0);
        setCurrentPage(pageResult.currentPage || 0);
      } else {
        toast.error('Có lỗi xảy ra khi tìm kiếm');
      }
    } catch (error) {
      console.error('Search error:', error);
      toast.error('Không thể kết nối đến máy chủ');
      setProducts([]);
    } finally {
      setIsLoading(false);
    }
  };

  const handleSubmit = (e) => {
    if (e) e.preventDefault();
    handleSearch(0);
  };

  const onPageClick = (pageIndex) => {
    handleSearch(pageIndex);
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  const renderSkeletons = () => {
    return Array(6).fill(0).map((_, index) => (
      <div key={index} className="rounded-luxury border border-gray-100 overflow-hidden shadow-sm animate-pulse">
        <div className="bg-gray-200 aspect-[3/4] w-full"></div>
        <div className="p-4 space-y-3">
          <div className="h-4 bg-gray-200 rounded w-1/3"></div>
          <div className="h-5 bg-gray-200 rounded w-3/4"></div>
          <div className="h-5 bg-gray-200 rounded w-1/2"></div>
        </div>
      </div>
    ));
  };

  return (
    <div className="bg-slate-50 min-h-screen py-10 font-sans">
      <div className="container mx-auto px-4 max-w-7xl">
        <div className="flex flex-col md:flex-row justify-between items-start md:items-center mb-8 gap-4">
          <h1 className="text-3xl  font-bold text-primary">Tìm Kiếm Nâng Cao</h1>
          <form onSubmit={handleSubmit} className="relative w-full md:w-80">
            <input
              type="text"
              placeholder="Tìm kiếm mẫu đồng hồ..."
              className="w-full pl-4 pr-10 py-2.5 rounded-luxury border border-gray-200 focus:outline-none focus:border-gold focus:ring-1 focus:ring-gold transition-colors"
              value={filters.keyword}
              onChange={(e) => handleFilterChange('keyword', e.target.value)}
            />
            <button type="submit" className="absolute right-3 top-1/2 -translate-y-1/2 text-gray-400 hover:text-gold transition-colors">
              <Search size={20} />
            </button>
          </form>
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-12 gap-8">
          {/* Sidebar */}
          <div className="lg:col-span-3">
            <div className="bg-white p-6 rounded-luxury shadow-card sticky top-24 border border-gray-50">
              <div className="flex items-center gap-2 mb-6 pb-4 border-b border-gray-100 text-primary">
                <SlidersHorizontal size={20} />
                <h2 className=" font-semibold text-lg">BỘ LỌC NÂNG CAO</h2>
              </div>

              {/* Thương hiệu */}
              <div className="mb-6">
                <h3 className="font-medium text-gray-800 mb-4 text-sm uppercase">Thương Hiệu</h3>
                <select
                  className="w-full p-2 border border-gray-200 rounded focus:border-gold outline-none"
                  value={filters.brandId}
                  onChange={(e) => handleFilterChange('brandId', e.target.value)}
                >
                  <option value="">Tất cả thương hiệu</option>
                  {brands.map(b => (
                    <option key={b.id} value={b.id}>{b.name}</option>
                  ))}
                </select>
              </div>

              {/* Đối Tượng / Watch Type */}
              <div className="mb-6">
                <h3 className="font-medium text-gray-800 mb-4 text-sm uppercase">Đối Tượng</h3>
                <select
                  className="w-full p-2 border border-gray-200 rounded focus:border-gold outline-none"
                  value={filters.watchTypeId}
                  onChange={(e) => handleFilterChange('watchTypeId', e.target.value)}
                >
                  <option value="">Tất cả</option>
                  {watchTypes.map(w => (
                    <option key={w.id} value={w.id}>{w.name}</option>
                  ))}
                </select>
              </div>

              {/* Loại máy */}
              <div className="mb-6">
                <h3 className="font-medium text-gray-800 mb-4 text-sm uppercase">Loại Máy</h3>
                <select
                  className="w-full p-2 border border-gray-200 rounded focus:border-gold outline-none"
                  value={filters.movementTypeId}
                  onChange={(e) => handleFilterChange('movementTypeId', e.target.value)}
                >
                  <option value="">Tất cả máy</option>
                  {movementTypes.map(m => (
                    <option key={m.id} value={m.id}>{m.name}</option>
                  ))}
                </select>
              </div>

              {/* Kiểu dáng */}
              <div className="mb-6">
                <h3 className="font-medium text-gray-800 mb-4 text-sm uppercase">Kiểu Dáng</h3>
                <select
                  className="w-full p-2 border border-gray-200 rounded focus:border-gold outline-none"
                  value={filters.styleId}
                  onChange={(e) => handleFilterChange('styleId', e.target.value)}
                >
                  <option value="">Tất cả</option>
                  {styles.map(s => (
                    <option key={s.id} value={s.id}>{s.name}</option>
                  ))}
                </select>
              </div>

              {/* Chất liệu kính */}
              <div className="mb-6">
                <h3 className="font-medium text-gray-800 mb-4 text-sm uppercase">Chất Liệu Kính</h3>
                <select
                  className="w-full p-2 border border-gray-200 rounded focus:border-gold outline-none"
                  value={filters.glassMaterialId}
                  onChange={(e) => handleFilterChange('glassMaterialId', e.target.value)}
                >
                  <option value="">Tất cả</option>
                  {glassMaterials.map(g => (
                    <option key={g.id} value={g.id}>{g.name}</option>
                  ))}
                </select>
              </div>

              {/* Hình dáng mặt số */}
              <div className="mb-6">
                <h3 className="font-medium text-gray-800 mb-4 text-sm uppercase">Hình Dáng Mặt Số</h3>
                <select
                  className="w-full p-2 border border-gray-200 rounded focus:border-gold outline-none"
                  value={filters.dialShapeId}
                  onChange={(e) => handleFilterChange('dialShapeId', e.target.value)}
                >
                  <option value="">Tất cả</option>
                  {dialShapes.map(d => (
                    <option key={d.id} value={d.id}>{d.name}</option>
                  ))}
                </select>
              </div>

              {/* Khoảng giá */}
              <div className="mb-8">
                <h3 className="font-medium text-gray-800 mb-4 text-sm uppercase">Khoảng Giá (VNĐ)</h3>
                <div className="flex flex-col space-y-3">
                  <input
                    type="number"
                    placeholder="Giá thấp nhất..."
                    className="w-full p-2 border border-gray-200 rounded focus:border-gold outline-none"
                    value={filters.minPrice}
                    onChange={(e) => handleFilterChange('minPrice', e.target.value)}
                  />
                  <input
                    type="number"
                    placeholder="Giá cao nhất..."
                    className="w-full p-2 border border-gray-200 rounded focus:border-gold outline-none"
                    value={filters.maxPrice}
                    onChange={(e) => handleFilterChange('maxPrice', e.target.value)}
                  />
                </div>
              </div>

              <button
                onClick={handleSubmit}
                className="w-full bg-primary text-white py-3 rounded-luxury hover:bg-opacity-90 transition-colors font-medium flex justify-center items-center gap-2"
              >
                <Search size={18} /> Tìm Kiếm
              </button>
            </div>
          </div>

          {/* Main Content */}
          <div className="lg:col-span-9">
            <div className="mb-6 text-sm text-gray-500">
              Tìm thấy <span className="font-semibold text-primary">{totalElements}</span> sản phẩm phù hợp
            </div>

            <div className="grid grid-cols-2 md:grid-cols-3 xl:grid-cols-4 gap-4 md:gap-6">
              {isLoading ? (
                renderSkeletons()
              ) : products.length > 0 ? (
                products.map((product) => (
                  <ProductCard key={product.id} product={product} />
                ))
              ) : (
                <div className="col-span-full py-20 text-center bg-white rounded-luxury border border-gray-100 shadow-sm">
                  <p className="text-gray-500 text-lg">Vui lòng điều chỉnh bộ lọc và nhấn tìm kiếm.</p>
                </div>
              )}
            </div>

            {/* Pagination */}
            {!isLoading && totalPages > 1 && (
              <div className="mt-12 flex justify-center items-center space-x-2">
                <button
                  onClick={() => onPageClick(currentPage - 1)}
                  disabled={currentPage === 0}
                  className="p-2 border border-gray-200 rounded-full hover:bg-gray-50 disabled:opacity-50 disabled:hover:bg-transparent transition-colors text-primary"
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
                  className="p-2 border border-gray-200 rounded-full hover:bg-gray-50 disabled:opacity-50 disabled:hover:bg-transparent transition-colors text-primary"
                >
                  <ChevronRight size={20} />
                </button>
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};

export default SearchPage;
