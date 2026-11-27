import { useState, useEffect } from 'react';
import { useSearchParams } from 'react-router-dom';
import ProductService from '../../../services/ProductService';
import toast from 'react-hot-toast';

//phụ kiện
const ACCESSORY_CATEGORY_ID =
  import.meta.env.VITE_ACCESSORY_CATEGORY_ID ||
  '86ba938a-9b26-4c4f-99ef-ee44e24f7ad0';

// Hook xử lý trang danh sách sản phẩm: đồng bộ URL, tải dữ liệu, lọc và phân trang.
export const useProductListing = () => {
  const [searchParams, setSearchParams] = useSearchParams();

  // State lưu danh sách sản phẩm, trạng thái tải và thông tin phân trang.
  const [data, setData] = useState([]);
  const [isLoading, setIsLoading] = useState(true);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [currentPage, setCurrentPage] = useState(0);

  // Extract params from URL
  const keyword = searchParams.get('keyword') || '';
  const categoryId = searchParams.get('categoryId') || '';
  const brandIds = searchParams.getAll('brandIds');
  const watchTypeIds = searchParams.getAll('watchTypeIds');
  const movementTypeIds = searchParams.getAll('movementTypeIds');
  const styleIds = searchParams.getAll('styleIds');
  const glassMaterialIds = searchParams.getAll('glassMaterialIds');
  const dialShapeIds = searchParams.getAll('dialShapeIds');
  const minPrice = searchParams.get('minPrice') || '';
  const maxPrice = searchParams.get('maxPrice') || '';
  const page = parseInt(searchParams.get('page') || '0', 10);
  const size = parseInt(searchParams.get('size') || '12', 10);
  const isAccessoryCategory = categoryId === ACCESSORY_CATEGORY_ID;

  const fetchProducts = async () => {
    try {
      setIsLoading(true);

      const params = {
        keyword: keyword || undefined,
        categoryIds: categoryId || undefined,
        brandIds: brandIds.length > 0 ? brandIds.join(",") : undefined,
        watchTypeIds:
          !isAccessoryCategory && watchTypeIds.length > 0
            ? watchTypeIds.join(",")
            : undefined,
        movementTypeIds:
          !isAccessoryCategory && movementTypeIds.length > 0
            ? movementTypeIds.join(",")
            : undefined,
        styleIds:
          !isAccessoryCategory && styleIds.length > 0
            ? styleIds.join(",")
            : undefined,
        glassMaterialIds:
          !isAccessoryCategory && glassMaterialIds.length > 0
            ? glassMaterialIds.join(",")
            : undefined,
        dialShapeIds:
          !isAccessoryCategory && dialShapeIds.length > 0
            ? dialShapeIds.join(",")
            : undefined,
        minPrice: !isAccessoryCategory ? minPrice || undefined : undefined,
        maxPrice: !isAccessoryCategory ? maxPrice || undefined : undefined,
        page,
        size,
      };
      
      const response = await ProductService.searchAdvanced(params);
      
      if (response && response.success) {
        const pageResult = response.data;
        setData(pageResult.data || []);
        setTotalPages(pageResult.totalPages || 0);
        setTotalElements(pageResult.totalElements || 0);
        setCurrentPage(pageResult.currentPage || 0);
      } else {
        toast.error('Có lỗi xảy ra khi tải danh sách sản phẩm');
      }
    } catch (error) {
      console.error('Error fetching products:', error);
      toast.error('Không thể kết nối đến máy chủ');
      setData([]);
    } finally {
      setIsLoading(false);
    }
  };

  useEffect(() => {
    // Fetching is the external synchronization performed by this effect.
    // eslint-disable-next-line react-hooks/set-state-in-effect
    fetchProducts();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [keyword, categoryId, brandIds.join(','), watchTypeIds.join(','), movementTypeIds.join(','), styleIds.join(','), glassMaterialIds.join(','), dialShapeIds.join(','), minPrice, maxPrice, page, size]);

  // Helpers to update URL params
  const updateParams = (newParams) => {
    const newSearchParams = new URLSearchParams();
    
    // Merge existing params with newParams (newParams overrides)
    // First, reconstruct current params into a JS object holding arrays
    const merged = {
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
        size: size.toString(),
        ...newParams,
        page: 0 // reset page on filter change
    };

    // Build newSearchParams
    Object.keys(merged).forEach(key => {
        const value = merged[key];
        if (Array.isArray(value)) {
            value.forEach(v => {
                if (v) newSearchParams.append(key, v);
            });
        } else if (value !== '' && value !== undefined && value !== null) {
            newSearchParams.append(key, value);
        }
    });

    setSearchParams(newSearchParams);
  };

  const handlePageChange = (newPage) => {
    const newSearchParams = new URLSearchParams(searchParams);
    newSearchParams.set('page', newPage);
    setSearchParams(newSearchParams);
  };

  return {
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
  };
};
