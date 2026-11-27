import { useState, useEffect, useCallback } from 'react';
import { useSearchParams } from 'react-router-dom';
import { toast } from 'react-hot-toast';

import ProductService from '../../../../services/ProductService';
import BrandService from '../../../../services/BrandService';
import WatchTypeService from '../../../../services/WatchTypeService';
import MovementTypeService from '../../../../services/MovementTypeService';
import DialShapeService from '../../../../services/DialShapeService';
import StyleService from '../../../../services/StyleService';
import GlassMaterialService from '../../../../services/GlassMaterialService';
import StrapMaterialService from '../../../../services/StrapMaterialService';
import CategoryService from '../../../../services/CategoryService';
import useConfirmDialog from '../../../../hooks/useConfirmDialog';

// Chuẩn hóa tên danh mục để so sánh không phụ thuộc dấu và chữ hoa/thường.
const normalizeName = (value = '') =>
  value
    .normalize('NFD')
    .replace(/[\u0300-\u036f]/g, '')
    .toLowerCase()
    .replace(/đ/g, 'd')
    .trim();

//tạo variant tương ứng vs backend
const createVariant = (variant = {}) => ({
  //ID tạm ở frontend để React có thể phân biệt các variant khi render danh sách.
  _key: variant._key || crypto.randomUUID(),
  id: variant.id || undefined,
  sku: variant.sku || '',
  strapMaterialId: variant.strapMaterialId || '',
  colorScheme: variant.colorScheme || '',
  listedPrice: variant.listedPrice ?? 0,
  lowStockThreshold: variant.lowStockThreshold ?? 0,
  imageUrl: variant.imageUrl || ''
});
//tạo form thêm sản phẩm
const createEmptyProductForm = (categoryId = '') => ({
  name: '',
  categoryId,
  brandId: '',
  watchTypeId: '',
  movementTypeId: '',
  dialShapeId: '',
  styleId: '',
  glassMaterialId: '',
  waterResistance: '',
  dialSize: '',
  detailedDescription: '',
  warrantyMonths: 12,
  variants: [createVariant()]
});
//hooks file gom logic của module Quản lý sản phẩm để components ko bị quá dài.
// Hook xử lý module Đồng hồ: tải dữ liệu, lọc, phân trang, CRUD và quản lý biến thể.
export default function useProductManagement() {
  const { requestConfirm, confirmDialogProps } = useConfirmDialog();
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(true);
  //filter để lọc
  const [filters, setFilters] = useState({
    keyword: '',
    brandIds: [],
    watchTypeIds: [],
    movementTypeIds: [],
    styleIds: [],
    glassMaterialIds: [],
    dialShapeIds: []
  });
  const [searchParams, setSearchParams] = useSearchParams();
  //Phân trang bằng URL
  const page = parseInt(searchParams.get('page') || '0', 10);
  const limit = parseInt(searchParams.get('limit') || '10', 10);

  //setPage admin bấm trang 3 thì admin bấm trang 3
  const setPage = (newPage) => {
    setSearchParams(prev => {
      prev.set('page', newPage);
      return prev;
    });
  };

  const setLimit = (newLimit) => {
    setSearchParams(prev => {
      prev.set('limit', newLimit);
      prev.set('page', 0);
      return prev;
    });
  };

  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);

  // Master data dữ liệu này dùng để tạo dropdown/select
  const [brands, setBrands] = useState([]);
  const [watchTypes, setWatchTypes] = useState([]);
  const [movementTypes, setMovementTypes] = useState([]);
  const [dialShapes, setDialShapes] = useState([]);
  const [styles, setStyles] = useState([]);
  const [glassMaterials, setGlassMaterials] = useState([]);
  const [strapMaterials, setStrapMaterials] = useState([]);
  const [watchCategory, setWatchCategory] = useState(null);

  // Modal
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [isDetailModalOpen, setIsDetailModalOpen] = useState(false);
  const [selectedProduct, setSelectedProduct] = useState(null);
  const [editingId, setEditingId] = useState(null);
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [formData, setFormData] = useState(createEmptyProductForm);
  const [formErrors, setFormErrors] = useState({});
  //lấy danh sách sản phẩm
  const fetchProducts = useCallback(async () => {
    // Không tải toàn bộ sản phẩm khi chưa xác định được danh mục Đồng hồ.
    if (!watchCategory?.id) {
      setProducts([]);
      setTotalPages(0);
      setTotalElements(0);
      setLoading(false);
      return;
    }

    try {
      setLoading(true);
      //filter search
      const params = {
        //không gửi filter rỗng lên backend khi là undefined
        keyword: filters.keyword || undefined,
        categoryIds: [watchCategory.id],
        brandIds: filters.brandIds.length > 0 ? filters.brandIds : undefined,
        watchTypeIds: filters.watchTypeIds.length > 0 ? filters.watchTypeIds : undefined,
        movementTypeIds: filters.movementTypeIds.length > 0 ? filters.movementTypeIds : undefined,
        styleIds: filters.styleIds.length > 0 ? filters.styleIds : undefined,
        glassMaterialIds: filters.glassMaterialIds.length > 0 ? filters.glassMaterialIds : undefined,
        dialShapeIds: filters.dialShapeIds.length > 0 ? filters.dialShapeIds : undefined,
        page,
        size: limit
      };
      //gọi service
      const res = await ProductService.searchAdvanced(params);
      const data = res?.data || [];
      const content = data.data || [];
      //nếu content là mảng thì setProducts, nếu ko thì setProducts rỗng
      setProducts(Array.isArray(content) ? content : []);
      setTotalPages(data.totalPages || 0);
      setTotalElements(data.totalElements || 0);
    } catch (error) {
      console.error(error);
      toast.error('Lỗi khi tải danh sách sản phẩm');
    } finally {
      setLoading(false);
    }
  }, [filters, page, limit, watchCategory]);

  const fetchMasterData = useCallback(async () => {
    try {
      const [brandRes, catRes, moveRes, dialRes, styleRes, glassRes, strapRes, categoryRes] = await Promise.all([
        BrandService.getAll(0, 100),
        WatchTypeService.getAll(0, 100),
        MovementTypeService.getAll(0, 100),
        DialShapeService.getAll(0, 100),
        StyleService.getAll(0, 100),
        GlassMaterialService.getAll(0, 100),
        StrapMaterialService.getAll(0, 100),
        CategoryService.getAll(0, 100)
      ]);
      //vì res trả về giống nhau nên viết hàm đễ gọn (movementRes.data.data)
      const extractData = (res) => {
        const data = res?.data || [];
        const content = data.data || [];
        return Array.isArray(content) ? content : [];
      };

      setBrands(extractData(brandRes));
      setWatchTypes(extractData(catRes));
      setMovementTypes(extractData(moveRes));
      setDialShapes(extractData(dialRes));
      setStyles(extractData(styleRes));
      setGlassMaterials(extractData(glassRes));
      setStrapMaterials(extractData(strapRes));
      const category = extractData(categoryRes)
        .find((item) => normalizeName(item.name) === 'dong ho');
      setWatchCategory(category || null);
      if (!category) toast.error('Không tìm thấy danh mục Đồng hồ.');
    } catch (error) {
      console.error("Lỗi lấy Master Data:", error);
      setWatchCategory(null);
    }
  }, []);

  useEffect(() => {
    // Fetching remote master data is the synchronization performed by this effect.
    // eslint-disable-next-line react-hooks/set-state-in-effect
    fetchMasterData();
  }, [fetchMasterData]);

  useEffect(() => {
    // Chỉ tải danh sách sau khi đã xác định được danh mục Đồng hồ.
    // eslint-disable-next-line react-hooks/set-state-in-effect
    fetchProducts();
  }, [fetchProducts]);

  //hàm Dùng khi submit form tìm kiếm
  const handleSearch = (e) => {

    if (e)
      //Ngăn browser reload trang khi submit <form>.
      e.preventDefault();
    setPage(0);
    fetchProducts();
  };

  //Đây là handler chung cho tất cả filter.
  const handleFilterChange = (field, value) => {
    //nếu field là keyword thì setFilters.keyword = value
    if (field === 'keyword') {
      setFilters(prev => ({ ...prev, [field]: value }));
    } else {
      //còn các filter khác thì setFilters[field] = [...arr, value] hoặc filter ra nếu đã có value
      setFilters(prev => {
        const arr = prev[field] || [];
        if (arr.includes(value)) {
          return { ...prev, [field]: arr.filter(item => item !== value) };
        } else {
          return { ...prev, [field]: [...arr, value] };
        }
      });
    }
  };

  //xóa filter
  const clearFilters = () => {
    setFilters({
      keyword: '',
      brandIds: [],
      watchTypeIds: [],
      movementTypeIds: [],
      styleIds: [],
      glassMaterialIds: [],
      dialShapeIds: []
    });
  };
  //khi ấn thêm reset form
  const openAddModal = () => {
    // Không mở form nếu chưa xác định được danh mục bắt buộc của Đồng hồ.
    if (!watchCategory?.id) {
      toast.error('Chưa tải được danh mục Đồng hồ.');
      return;
    }
    setFormData(createEmptyProductForm(watchCategory.id));
    setFormErrors({});
    setEditingId(null);
    setIsModalOpen(true);
  };
  //khi ấn xem
  const openDetailModal = (product) => {
    setSelectedProduct(product);
    setIsDetailModalOpen(true);
  };
  //khi ấn edit
  const openEditModal = (product) => {
    //set để biết là đang edit sản phẩm nào
    setEditingId(product.id);
    
    //set data lên form sửa
    const formVariants = (product.variants || []).map(v => createVariant({
      id: v.id || undefined,
      sku: v.sku,
      strapMaterialId: v.strapMaterial?.id || '',
      colorScheme: v.colorScheme,
      listedPrice: v.listedPrice,
      lowStockThreshold: v.lowStockThreshold ?? 0,
      imageUrl: v.imageUrl || ''
    }));

    //set formData với dữ liệu sản phẩm và các variant
    setFormData({
      name: product.name || '',
      categoryId: product.category?.id || watchCategory?.id || '',
      brandId: product.brand?.id || '',
      watchTypeId: product.watchType?.id || '',
      movementTypeId: product.movementType?.id || '',
      dialShapeId: product.dialShape?.id || '',
      styleId: product.style?.id || '',
      glassMaterialId: product.glassMaterial?.id || '',
      waterResistance: product.waterResistance || '',
      dialSize: product.dialSize || '',
      detailedDescription: product.detailedDescription || '',
      warrantyMonths: product.warrantyMonths || 12,
      variants: formVariants.length > 0 ? formVariants : [createVariant()]
    });
    setFormErrors({});
    setIsModalOpen(true);
  };

  //Đây là handler chung cho input.([name]: value thì lấy name của input để set value vào formData)
  const handleFormChange = (event) => {
    const { name, value } = event.target;
    setFormData((current) => ({ ...current, [name]: value }));
    setFormErrors((current) => ({ ...current, [name]: undefined }));
  };
  //?? - Handler cho các trường trong variant
  const handleVariantChange = (index, field, value) => {
    setFormData((current) => ({
      ...current,
      variants: current.variants.map((variant, variantIndex) =>
        variantIndex === index ? { ...variant, [field]: value } : variant
      )
    }));
    setFormErrors((current) => {
      if (!current.variants) return current;
      const variantErrors = [...current.variants];
      variantErrors[index] = { ...(variantErrors[index] || {}), [field]: undefined };
      return { ...current, variants: variantErrors };
    });
  };

  //thêm 1 biến thể
  const addVariant = () => {
    setFormData((current) => ({
      ...current,
      variants: [...current.variants, createVariant()]
    }));
    setFormErrors((current) => ({ ...current, variantsRoot: undefined }));
  };
  //removeVariant(1)→ xóa variant thứ 2
  const removeVariant = (index) => {
    setFormData((current) => ({
      ...current,
      variants: current.variants.filter((_, variantIndex) => variantIndex !== index)
    }));
    setFormErrors((current) => ({
      ...current,
      variants: current.variants?.filter((_, variantIndex) => variantIndex !== index)
    }));
  };
  //wrapper
  const setVariantImage = (index, imageUrl) => {
    handleVariantChange(index, 'imageUrl', imageUrl);
  };
  //xóa sản phẩm
  const handleSoftDelete = async (id) => {
    const confirmed = await requestConfirm({
      title: 'Ẩn sản phẩm',
      message: 'Bạn có chắc muốn ẩn/xóa mềm sản phẩm này?',
      confirmText: 'Ẩn sản phẩm',
      variant: 'danger',
    });
    if (!confirmed) return;
    try {
      await ProductService.delete(id);
      toast.success('Đã ẩn sản phẩm');
      fetchProducts();
    } catch (error) {
      console.error(error);
      toast.error('Lỗi khi xóa sản phẩm');
    }
  };
  //thêm,sửa sản phẩm
  // VALIDATE FORM: Kiểm tra thông tin đồng hồ và từng biến thể trước khi lưu.
  const onSubmitForm = async (event) => {
    event.preventDefault();
    const validationErrors = {};
    const requiredFields = [
      'name', 'categoryId', 'brandId', 'watchTypeId', 'movementTypeId', 'dialShapeId',
      'styleId', 'glassMaterialId', 'waterResistance', 'dialSize'
    ];
    requiredFields.forEach((field) => {
      if (!String(formData[field] ?? '').trim()) {
        validationErrors[field] = field === 'name' ? 'Vui lòng nhập tên' : 'Bắt buộc';
      }
    });
    if (formData.warrantyMonths === '' || Number(formData.warrantyMonths) < 0) {
      validationErrors.warrantyMonths = 'Bắt buộc và không được âm';
    }
    // Chỉ cho phép form này lưu sản phẩm thuộc danh mục Đồng hồ.
    if (!watchCategory?.id || formData.categoryId !== watchCategory.id) {
      validationErrors.categoryId = 'Danh mục phải là Đồng hồ';
    }
    if (formData.variants.length === 0) {
      validationErrors.variantsRoot = 'Vui lòng thêm ít nhất một phiên bản';
    }
    const variantErrors = formData.variants.map((variant) => {
      const errors = {};
      if (!variant.sku.trim()) errors.sku = 'Bắt buộc';
      if (!variant.colorScheme.trim()) errors.colorScheme = 'Bắt buộc';
      if (!variant.strapMaterialId) errors.strapMaterialId = 'Bắt buộc';
      if (variant.listedPrice === '' || Number(variant.listedPrice) < 1) errors.listedPrice = 'Phải lớn hơn 0';
      if (variant.lowStockThreshold === '' || Number(variant.lowStockThreshold) < 0) {
        errors.lowStockThreshold = 'Phải là số không âm';
      }
      return errors;
    });
    if (variantErrors.some((errors) => Object.keys(errors).length > 0)) {
      validationErrors.variants = variantErrors;
    }
    if (Object.keys(validationErrors).length > 0) {
      setFormErrors(validationErrors);
      return;
    }

    try {
      setIsSubmitting(true);
      //chuyển Form Model thành Backend Request DTO
      const payload = {
        name: formData.name,
        categoryId: watchCategory.id,
        brandId: formData.brandId,
        watchTypeId: formData.watchTypeId,
        movementTypeId: formData.movementTypeId,
        dialShapeId: formData.dialShapeId,
        styleId: formData.styleId,
        glassMaterialId: formData.glassMaterialId,
        waterResistance: formData.waterResistance,
        dialSize: formData.dialSize,
        detailedDescription: formData.detailedDescription,
        warrantyMonths: Number(formData.warrantyMonths) || 12,
        variants: formData.variants.map(v => ({
          id: v.id || undefined,
          sku: v.sku,
          strapMaterialId: v.strapMaterialId,
          colorScheme: v.colorScheme,
          listedPrice: Number(v.listedPrice),
          lowStockThreshold: Number(v.lowStockThreshold),
          imageUrl: v.imageUrl
        }))
      };

      //sửa sản phẩm
      if (editingId) {
        await ProductService.update(editingId, payload);
        toast.success('Cập nhật sản phẩm thành công!');
      } else {
        //thêm sp
        await ProductService.create(payload);
        toast.success('Thêm sản phẩm thành công!');
      }
      
      setIsModalOpen(false);
      fetchProducts();
    } catch (error) {
      console.error(error);
      toast.error(error.response?.data?.message || 'Có lỗi xảy ra khi lưu dữ liệu');
    } finally {
      setIsSubmitting(false);
    }
  };

  //cấu hình hiển thị giá sản phẩm dựa trên các variant
  const calculateDisplayPrice = (variants) => {
    if (!variants || variants.length === 0) return '0 đ';
    const prices = variants.map(v => v.listedPrice);
    const min = Math.min(...prices);
    const max = Math.max(...prices);
    if (min === max) return `${min.toLocaleString('vi-VN')} đ`;
    return `${min.toLocaleString('vi-VN')} - ${max.toLocaleString('vi-VN')} đ`;
  };

  //đếm tồn kho
  const calculateTotalStock = (variants) => {
    if (!variants || variants.length === 0) return 0;
    return variants.reduce((sum, v) => sum + v.quantity, 0);
  };

  return {
    products,
    loading,
    filters,
    setFilters,
    handleFilterChange,
    clearFilters,
    page,
    setPage,
    limit,
    setLimit,
    totalPages,
    totalElements,
    brands,
    watchTypes,
    movementTypes,
    dialShapes,
    styles,
    glassMaterials,
    strapMaterials,
    watchCategory,
    isModalOpen,
    setIsModalOpen,
    isDetailModalOpen,
    setIsDetailModalOpen,
    selectedProduct,
    editingId,
    isSubmitting,
    formData,
    formErrors,
    handleFormChange,
    handleVariantChange,
    addVariant,
    removeVariant,
    setVariantImage,
    handleSearch,
    openAddModal,
    openEditModal,
    openDetailModal,
    handleSoftDelete,
    onSubmitForm,
    calculateDisplayPrice,
    calculateTotalStock,
    confirmDialogProps,
  };
}
