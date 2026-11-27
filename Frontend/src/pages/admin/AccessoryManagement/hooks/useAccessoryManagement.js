import { useCallback, useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import toast from 'react-hot-toast';
import BrandService from '../../../../services/BrandService';
import CategoryService from '../../../../services/CategoryService';
import ProductService from '../../../../services/ProductService';
import useConfirmDialog from '../../../../hooks/useConfirmDialog';

const normalizeName = (value = '') =>
  value.normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLowerCase().trim();

const emptyForm = () => ({
  name: '',
  brandId: '',
  sku: '',
  listedPrice: '',
  imageUrl: '',
  detailedDescription: '',
  variantId: undefined,
  importPrice: undefined,
  colorScheme: 'Mặc định',
});

const extractRows = (response) => {
  const pageResult = response?.data || {};
  return {
    rows: Array.isArray(pageResult.data) ? pageResult.data : [],
    totalPages: pageResult.totalPages || 0,
    totalElements: pageResult.totalElements || 0,
  };
};

//quản lý phụ kiện 
// Hook xử lý module Phụ kiện: tải dữ liệu, lọc, phân trang, CRUD và trạng thái modal.
export default function useAccessoryManagement() {
  const { requestConfirm, confirmDialogProps } = useConfirmDialog();
  const [searchParams, setSearchParams] = useSearchParams();
  //mặc định page = 0, limit = 10
  const page = Number.parseInt(searchParams.get('page') || '0', 10);
  const limit = Number.parseInt(searchParams.get('limit') || '10', 10);

  const [keyword, setKeyword] = useState('');
  const [products, setProducts] = useState([]);
  const [brands, setBrands] = useState([]);
  const [accessoryCategory, setAccessoryCategory] = useState(null);
  const [loading, setLoading] = useState(true);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [editingId, setEditingId] = useState(null);
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [formData, setFormData] = useState(emptyForm);
  const [errors, setErrors] = useState({});

  //set lại page 
  const setPage = (nextPage) => {
    setSearchParams((current) => {
      current.set('page', String(nextPage));
      return current;
    });
  };
  //set lại limit
  const setLimit = (nextLimit) => {
    setSearchParams((current) => {
      current.set('limit', String(nextLimit));
      current.set('page', '0');
      return current;
    });
  };

  useEffect(() => {
    //fetch danh mục và thương hiệu phụ kiện 
    const fetchMasterData = async () => {
      try {
        const [categoryResponse, brandResponse] = await Promise.all([
          CategoryService.getAll(0, 100),
          BrandService.getAll(0, 100),
        ]);
        const categories = extractRows(categoryResponse).rows;
        const loadedBrands = extractRows(brandResponse).rows;
        const category = categories.find((item) => normalizeName(item.name) === 'phu kien')
          || categories.find((item) => normalizeName(item.name).includes('phu kien'));
        setBrands(loadedBrands);
        setAccessoryCategory(category || null);
        if (!category) toast.error('Không tìm thấy danh mục Phụ kiện.');
      } catch (error) {
        console.error(error);
        toast.error('Không thể tải danh mục và thương hiệu.');
      }
    };
    fetchMasterData();
  }, []);

  //fetch phụ kiện 
  const fetchAccessories = useCallback(async () => {
    if (!accessoryCategory?.id) {
      setProducts([]);
      setLoading(false);
      return;
    }
    try {
      setLoading(true);
      const response = await ProductService.searchAdvanced({
        keyword: keyword.trim() || undefined,
        categoryIds: [accessoryCategory.id],
        page,
        size: limit,
      });
      const result = extractRows(response);
      setProducts(result.rows);
      setTotalPages(result.totalPages);
      setTotalElements(result.totalElements);
    } catch (error) {
      console.error(error);
      toast.error('Không thể tải danh sách phụ kiện.');
    } finally {
      setLoading(false);
    }
  }, [accessoryCategory, keyword, limit, page]);

  useEffect(() => {
    // Fetching remote list data is the synchronization performed by this effect.
    // eslint-disable-next-line react-hooks/set-state-in-effect
    fetchAccessories();
  }, [fetchAccessories]);

  //mở form thêm
  const openAddModal = () => {
    setEditingId(null);
    setFormData(emptyForm());
    setErrors({});
    setIsModalOpen(true);
  };
  //mở form sửa
  const openEditModal = (product) => {
    const variant = product.variants?.[0] || {};
    //set lại dữ liệu form với dữ liệu của sản phẩm được chọn
    setEditingId(product.id);
    //fill dữ liệu
    setFormData({
      name: product.name || '',
      brandId: product.brand?.id || '',
      sku: variant.sku || '',
      listedPrice: variant.listedPrice ?? '',
      imageUrl: variant.imageUrl || '',
      detailedDescription: product.detailedDescription || '',
      variantId: variant.id || undefined,
      importPrice: variant.importPrice,
      colorScheme: variant.colorScheme || 'Mặc định',
    });
    setErrors({});
    setIsModalOpen(true);
  };

  //xử lý thay đổi sẽ set lại dữ liệu form và xóa lỗi tương ứng
  const handleChange = (event) => {
    const { name, value } = event.target;
    setFormData((current) => ({ ...current, [name]: value }));
    setErrors((current) => ({ ...current, [name]: undefined }));
  };

  //thêm ảnh
  const setImageUrl = (imageUrl) => {
    setFormData((current) => ({ ...current, imageUrl }));
    setErrors((current) => ({ ...current, imageUrl: undefined }));
  };

  // VALIDATE FORM: Kiểm tra tên, thương hiệu, SKU, giá và hình ảnh phụ kiện.
  const validate = () => {
    const nextErrors = {};
    if (!formData.name.trim()) nextErrors.name = 'Vui lòng nhập tên phụ kiện.';
    if (!formData.brandId) nextErrors.brandId = 'Vui lòng chọn thương hiệu.';
    if (!formData.sku.trim()) nextErrors.sku = 'Vui lòng nhập mã SKU.';
    if (formData.listedPrice === '' || Number(formData.listedPrice) <= 0) nextErrors.listedPrice = 'Giá phải lớn hơn 0.';
    if (!formData.imageUrl) nextErrors.imageUrl = 'Vui lòng chọn hình ảnh.';
    setErrors(nextErrors);
    return Object.keys(nextErrors).length === 0;
  };

  //hàm submit form, nếu editingId tồn tại thì là sửa, ngược lại là thêm
  const submitForm = async (event) => {
    event.preventDefault();
    if (!validate() || !accessoryCategory?.id) return;

    const listedPrice = Number(formData.listedPrice);
    const importPrice = editingId && formData.importPrice != null
      ? Number(formData.importPrice)
      : Math.max(1, Math.round(listedPrice * 0.7));
    //chuẩn bị dữ liệu
    const payload = {
      name: formData.name.trim(),
      categoryId: accessoryCategory.id,
      brandId: formData.brandId,
      watchTypeId: null,
      movementTypeId: null,
      dialShapeId: null,
      styleId: null,
      glassMaterialId: null,
      waterResistance: null,
      dialSize: null,
      detailedDescription: formData.detailedDescription.trim(),
      warrantyMonths: 0,
      variants: [{
        id: formData.variantId || undefined,
        sku: formData.sku.trim(),
        strapMaterialId: null,
        colorScheme: formData.colorScheme || 'Mặc định',
        listedPrice,
        importPrice,
        imageUrl: formData.imageUrl,
      }],
    };

    try {
      //true 
      setIsSubmitting(true);
      //là edit
      if (editingId) {
        await ProductService.update(editingId, payload);
        toast.success('Cập nhật phụ kiện thành công!');
      } else {
        //là tạo ms
        await ProductService.create(payload);
        toast.success('Thêm phụ kiện thành công!');
      }
      setIsModalOpen(false);
      await fetchAccessories();
    } catch (error) {
      console.error(error);
      toast.error(error.response?.data?.message || 'Không thể lưu phụ kiện.');
    } finally {
      setIsSubmitting(false);
    }
  };

  //xóa mềm 
  const deleteAccessory = async (id) => {
    const confirmed = await requestConfirm({
      title: 'Ẩn phụ kiện',
      message: 'Bạn có chắc muốn ẩn phụ kiện này?',
      confirmText: 'Ẩn phụ kiện',
      variant: 'danger',
    });
    if (!confirmed) return;
    try {
      await ProductService.delete(id);
      toast.success('Đã ẩn phụ kiện.');
      await fetchAccessories();
    } catch (error) {
      console.error(error);
      toast.error('Không thể xóa phụ kiện.');
    }
  };

  return {
    products,
    brands,
    accessoryCategory,
    loading,
    keyword,
    setKeyword,
    page,
    setPage,
    limit,
    setLimit,
    totalPages,
    totalElements,
    isModalOpen,
    setIsModalOpen,
    editingId,
    isSubmitting,
    formData,
    errors,
    handleChange,
    setImageUrl,
    openAddModal,
    openEditModal,
    submitForm,
    deleteAccessory,
    confirmDialogProps,
  };
}
