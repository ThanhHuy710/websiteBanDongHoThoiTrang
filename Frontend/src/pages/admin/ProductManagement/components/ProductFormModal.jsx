import { useState } from 'react';
import { ImagePlus, Loader2, Plus, X } from 'lucide-react';
import imageCompression from 'browser-image-compression';
import toast from 'react-hot-toast';
import Button from '../../../../components/ui/Button';
import UploadService from '../../../../services/UploadService';

const inputClass = 'w-full rounded-luxury border border-gray-300 px-3 py-2 outline-none focus:border-primary focus:ring-1 focus:ring-primary';

function FieldError({ message }) {
  return message ? <p className="mt-1 text-xs text-danger">{message}</p> : null;
}
//form Thêm/Sửa sản phẩm
export default function ProductFormModal({
  isOpen,
  onClose,
  editingId,
  isSubmitting,
  onSubmit,
  formData,
  errors,
  onChange,
  onVariantChange,
  onAddVariant,
  onRemoveVariant,
  onVariantImageChange,
  masterData,
}) {
  const [uploadingVariantIndex, setUploadingVariantIndex] = useState(null);
  const {
    brands = [],
    categories = [],
    watchTypes = [],
    movementTypes = [],
    dialShapes = [],
    styles = [],
    glassMaterials = [],
    strapMaterials = [],
  } = masterData;

  if (!isOpen) return null;

  const handleVariantImageUpload = async (event, index) => {
    const file = event.target.files?.[0];
    if (!file) return;
    if (!file.type.startsWith('image/')) {
      toast.error('Vui lòng chọn một tệp hình ảnh.');
      return;
    }

    try {
      setUploadingVariantIndex(index);
      const compressedFile = await imageCompression(file, {
        maxSizeMB: 1,
        maxWidthOrHeight: 1280,
        useWebWorker: true,
      });
      const variant = formData.variants[index];
      const url = variant?.id
        ? await UploadService.uploadProductImage(variant.id, compressedFile)
        : await UploadService.uploadImage(compressedFile, 'watch_store/products');
      onVariantImageChange(index, url);
      toast.success('Tải ảnh lên thành công.');
    } catch (error) {
      console.error(error);
      toast.error('Không thể tải ảnh lên.');
    } finally {
      setUploadingVariantIndex(null);
      event.target.value = '';
    }
  };

  const variantClass = (index, field) =>
    `${inputClass} px-2 py-1.5 text-sm ${errors.variants?.[index]?.[field] ? 'border-danger' : ''}`;

  const renderSelect = (name, label, options, error) => (
    <div>
      <label className="mb-1 block text-sm font-medium text-gray-700">{label}</label>
      <select name={name} value={formData[name] || ''} onChange={onChange} className={inputClass}>
        <option value="">-- Chọn --</option>
        {options.map((option) => <option key={option.id} value={option.id}>{option.name}</option>)}
      </select>
      <FieldError message={error} />
    </div>
  );

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4">
      <button
        type="button"
        aria-label="Đóng"
        className="absolute inset-0 bg-slate-900/40 backdrop-blur-sm"
        onClick={() => !isSubmitting && onClose()}
      />
      <div className="relative flex max-h-[92vh] w-full max-w-6xl flex-col rounded-2xl bg-white shadow-xl">
        <header className="flex shrink-0 items-center justify-between border-b border-gray-100 p-6">
          <h2 className="text-xl font-bold text-primary">
            {editingId ? 'Sửa sản phẩm' : 'Thêm sản phẩm mới'}
          </h2>
          <button type="button" onClick={() => !isSubmitting && onClose()} className="p-1 text-gray-400 hover:text-gray-700">
            <X size={22} />
          </button>
        </header>

        <div className="flex-1 overflow-y-auto p-6">
          <form id="productForm" onSubmit={onSubmit} className="space-y-7">
            <section>
              <h3 className="mb-4 border-b border-gray-100 pb-2 text-lg font-bold text-primary">Thông tin chung</h3>
              <div className="grid grid-cols-1 gap-4 md:grid-cols-3">
                <div className="md:col-span-3">
                  <label className="mb-1 block text-sm font-medium text-gray-700">Tên sản phẩm *</label>
                  <input name="name" value={formData.name} onChange={onChange} className={inputClass} />
                  <FieldError message={errors.name} />
                </div>

                <div>
                  <label className="mb-1 block text-sm font-medium text-gray-700">Danh mục *</label>
                  <select name="categoryId" value={formData.categoryId || ''} onChange={onChange} className={inputClass} disabled>
                    <option value="">-- Chọn danh mục --</option>
                    {categories.map((category) => (
                      <option key={category.id} value={category.id}>
                        {category.parentId ? `↳ ${category.name}` : category.name}
                      </option>
                    ))}
                  </select>
                  <FieldError message={errors.categoryId} />
                </div>

                {renderSelect('brandId', 'Thương hiệu *', brands, errors.brandId)}

                <div>
                  <label className="mb-1 block text-sm font-medium text-gray-700">Bảo hành (tháng) *</label>
                  <input type="number" min="0" name="warrantyMonths" value={formData.warrantyMonths} onChange={onChange} className={inputClass} />
                  <FieldError message={errors.warrantyMonths} />
                </div>

                {renderSelect('watchTypeId', 'Phân loại đồng hồ *', watchTypes, errors.watchTypeId)}
                {renderSelect('movementTypeId', 'Loại máy *', movementTypes, errors.movementTypeId)}
                {renderSelect('dialShapeId', 'Kiểu dáng mặt *', dialShapes, errors.dialShapeId)}
                {renderSelect('styleId', 'Phong cách *', styles, errors.styleId)}
                {renderSelect('glassMaterialId', 'Chất liệu kính *', glassMaterials, errors.glassMaterialId)}
                <div>
                  <label className="mb-1 block text-sm font-medium text-gray-700">Độ chống nước *</label>
                  <input name="waterResistance" value={formData.waterResistance} onChange={onChange} className={inputClass} placeholder="Ví dụ: 5 ATM" />
                  <FieldError message={errors.waterResistance} />
                </div>
                <div>
                  <label className="mb-1 block text-sm font-medium text-gray-700">Kích thước mặt số *</label>
                  <input name="dialSize" value={formData.dialSize} onChange={onChange} className={inputClass} placeholder="Ví dụ: 40 mm" />
                  <FieldError message={errors.dialSize} />
                </div>

                <div className="md:col-span-3">
                  <label className="mb-1 block text-sm font-medium text-gray-700">Mô tả chi tiết</label>
                  <textarea name="detailedDescription" value={formData.detailedDescription} onChange={onChange} rows={4} className={inputClass} />
                </div>
              </div>
            </section>

            <section>
              <div className="mb-4 flex items-center justify-between border-b border-gray-100 pb-2">
                <h3 className="text-lg font-bold text-primary">Danh sách biến thể</h3>
                <Button type="button" variant="outline" onClick={onAddVariant}>
                  <Plus size={16} className="mr-1" /> Thêm biến thể
                </Button>
              </div>
              <FieldError message={errors.variantsRoot} />

              {formData.variants.length === 0 ? (
                <div className="rounded-lg border border-dashed border-gray-300 bg-gray-50 py-7 text-center text-gray-400">
                  Chưa có biến thể nào.
                </div>
              ) : (
                <div className="overflow-x-auto">
                  <table className="w-full min-w-[900px] text-left">
                    <thead className="border-b bg-slate-50 text-xs text-gray-600">
                      <tr>
                        <th className="px-2 py-2">SKU *</th>
                        <th className="px-2 py-2">Phối màu *</th>
                        <th className="px-2 py-2">Dây đeo *</th>
                        <th className="px-2 py-2 font-medium text-slate-500">Giá bán (₫)</th>
                        <th className="px-2 py-2">Ngưỡng cảnh báo *</th>
                        <th className="px-2 py-2">Ảnh</th>
                        <th className="px-2 py-2" />
                      </tr>
                    </thead>
                    <tbody className="divide-y text-sm">
                      {formData.variants.map((variant, index) => (
                        <tr key={variant._key || variant.id || index}>
                          <td className="px-2 py-2"><input value={variant.sku} onChange={(e) => onVariantChange(index, 'sku', e.target.value)} className={variantClass(index, 'sku')} /></td>
                          <td className="px-2 py-2"><input value={variant.colorScheme} onChange={(e) => onVariantChange(index, 'colorScheme', e.target.value)} className={variantClass(index, 'colorScheme')} /></td>
                          <td className="px-2 py-2">
                            <select value={variant.strapMaterialId} onChange={(e) => onVariantChange(index, 'strapMaterialId', e.target.value)} className={variantClass(index, 'strapMaterialId')}>
                              <option value="">-- Chọn --</option>
                              {strapMaterials.map((item) => <option key={item.id} value={item.id}>{item.name}</option>)}
                            </select>
                          </td>
                          <td className="w-32 px-2 py-2"><input type="number" min="0" value={variant.listedPrice} onChange={(e) => onVariantChange(index, 'listedPrice', e.target.value)} className={variantClass(index, 'listedPrice')} /></td>
                          <td className="w-36 px-2 py-2">
                            <input
                              type="number"
                              min="0"
                              step="1"
                              aria-label="Ngưỡng cảnh báo hết hàng toàn hệ thống"
                              value={variant.lowStockThreshold}
                              onChange={(e) => onVariantChange(index, 'lowStockThreshold', e.target.value)}
                              className={variantClass(index, 'lowStockThreshold')}
                            />
                            <FieldError message={errors.variants?.[index]?.lowStockThreshold} />
                          </td>
                          <td className="px-2 py-2">
                            <label className="relative flex h-12 w-12 cursor-pointer items-center justify-center overflow-hidden rounded border bg-gray-50">
                              {variant.imageUrl ? <img src={variant.imageUrl} alt="" className="h-full w-full object-cover" /> : <ImagePlus size={20} className="text-gray-400" />}
                              {uploadingVariantIndex === index && <span className="absolute inset-0 flex items-center justify-center bg-white/80"><Loader2 size={18} className="animate-spin text-primary" /></span>}
                              <input type="file" accept="image/*" className="hidden" disabled={uploadingVariantIndex !== null || isSubmitting} onChange={(e) => handleVariantImageUpload(e, index)} />
                            </label>
                          </td>
                          <td className="px-2 py-2">
                            <button type="button" onClick={() => onRemoveVariant(index)} className="rounded p-2 text-danger hover:bg-red-50"><X size={17} /></button>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </section>
          </form>
        </div>

        <footer className="flex shrink-0 justify-end gap-3 border-t border-gray-100 p-6">
          <Button type="button" variant="outline" onClick={onClose} disabled={isSubmitting}>Hủy</Button>
          <Button type="submit" form="productForm" isLoading={isSubmitting}>Lưu thông tin</Button>
        </footer>
      </div>
    </div>
  );
}
