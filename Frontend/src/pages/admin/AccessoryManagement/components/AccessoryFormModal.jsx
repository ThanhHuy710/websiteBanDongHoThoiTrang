import { useState } from 'react';
import imageCompression from 'browser-image-compression';
import { ImagePlus, Loader2, X } from 'lucide-react';
import toast from 'react-hot-toast';
import Button from '../../../../components/ui/Button';
import UploadService from '../../../../services/UploadService';

const inputClass = 'w-full rounded-lg border border-gray-300 px-3 py-2.5 outline-none focus:border-primary focus:ring-1 focus:ring-primary';

function FieldError({ message }) {
  return message ? <p className="mt-1 text-xs text-danger">{message}</p> : null;
}

export default function AccessoryFormModal({
  isOpen,
  onClose,
  editingId,
  isSubmitting,
  formData,
  errors,
  brands,
  onChange,
  onImageChange,
  onSubmit,
}) {
  const [isUploading, setIsUploading] = useState(false);
  if (!isOpen) return null;

  const uploadImage = async (event) => {
    const file = event.target.files?.[0];
    if (!file) return;
    if (!file.type.startsWith('image/')) {
      toast.error('Vui lòng chọn đúng định dạng hình ảnh.');
      return;
    }
    try {
      setIsUploading(true);
      const compressed = await imageCompression(file, {
        maxSizeMB: 1,
        maxWidthOrHeight: 1280,
        useWebWorker: true,
      });
      //upload file ảnh phụ kiện 
      const imageUrl = await UploadService.uploadImage(compressed, 'watch_store/accessories');
      onImageChange(imageUrl);
      toast.success('Tải ảnh phụ kiện thành công.');
    } catch (error) {
      console.error(error);
      toast.error('Không thể tải ảnh phụ kiện.');
    } finally {
      setIsUploading(false);
      event.target.value = '';
    }
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4">
      <button type="button" aria-label="Đóng" className="absolute inset-0 bg-slate-900/40 backdrop-blur-sm" onClick={() => !isSubmitting && onClose()} />
      <div className="relative flex max-h-[92vh] w-full max-w-3xl flex-col overflow-hidden rounded-2xl bg-white shadow-xl">
        <header className="flex items-center justify-between border-b border-gray-100 p-6">
          <div>
            <h2 className="text-xl font-bold text-primary">{editingId ? 'Sửa phụ kiện' : 'Thêm phụ kiện mới'}</h2>
            <p className="mt-1 text-sm text-gray-500">Danh mục Phụ kiện được gán tự động.</p>
          </div>
          <button type="button" onClick={onClose} disabled={isSubmitting} className="p-1 text-gray-400 hover:text-gray-700"><X size={22} /></button>
        </header>

        <form id="accessoryForm" onSubmit={onSubmit} className="grid flex-1 gap-5 overflow-y-auto p-6 md:grid-cols-2">
          <div className="md:col-span-2">
            <label className="mb-1 block text-sm font-semibold text-gray-700">Hình ảnh *</label>
            <label className="relative flex h-44 cursor-pointer items-center justify-center overflow-hidden rounded-xl border border-dashed border-gray-300 bg-slate-50">
              {formData.imageUrl
                ? <img src={formData.imageUrl} alt="Phụ kiện" className="h-full w-full object-contain" />
                : <div className="text-center text-gray-400"><ImagePlus className="mx-auto mb-2" /><span className="text-sm">Chọn ảnh phụ kiện</span></div>}
              {isUploading && <span className="absolute inset-0 flex items-center justify-center bg-white/80"><Loader2 className="animate-spin text-primary" /></span>}
              <input type="file" accept="image/*" className="hidden" disabled={isUploading || isSubmitting} onChange={uploadImage} />
            </label>
            <FieldError message={errors.imageUrl} />
          </div>

          <div>
            <label className="mb-1 block text-sm font-semibold text-gray-700">Tên phụ kiện *</label>
            <input name="name" value={formData.name} onChange={onChange} className={inputClass} />
            <FieldError message={errors.name} />
          </div>
          <div>
            <label className="mb-1 block text-sm font-semibold text-gray-700">Mã SKU *</label>
            <input name="sku" value={formData.sku} onChange={onChange} className={inputClass} />
            <FieldError message={errors.sku} />
          </div>
          <div>
            <label className="mb-1 block text-sm font-semibold text-gray-700">Giá bán *</label>
            <input type="number" min="1" name="listedPrice" value={formData.listedPrice} onChange={onChange} className={inputClass} />
            <FieldError message={errors.listedPrice} />
          </div>
          <div>
            <label className="mb-1 block text-sm font-semibold text-gray-700">Thương hiệu *</label>
            <select name="brandId" value={formData.brandId} onChange={onChange} className={inputClass}>
              <option value="">-- Chọn thương hiệu --</option>
              {brands.map((brand) => <option key={brand.id} value={brand.id}>{brand.name}</option>)}
            </select>
            <FieldError message={errors.brandId} />
          </div>
          <div className="md:col-span-2">
            <label className="mb-1 block text-sm font-semibold text-gray-700">Mô tả</label>
            <textarea name="detailedDescription" value={formData.detailedDescription} onChange={onChange} rows={5} className={inputClass} />
          </div>
        </form>

        <footer className="flex justify-end gap-3 border-t border-gray-100 p-6">
          <Button type="button" variant="outline" onClick={onClose} disabled={isSubmitting}>Hủy</Button>
          <Button type="submit" form="accessoryForm" isLoading={isSubmitting} disabled={isUploading}>Lưu phụ kiện</Button>
        </footer>
      </div>
    </div>
  );
}
