import { X } from 'lucide-react';
import Button from '../../../../components/ui/Button';

export default function AttributeFormModal({
  title,
  isOpen,
  onClose,
  editingId,
  isSubmitting,
  onSubmit,
  formData,
  errors,
  onChange,
  isBrand = false,
  origins = []
}) {
  if (!isOpen) return null;

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 transition-all duration-300 opacity-100 visible">
      <div className="absolute inset-0 bg-slate-900/40 backdrop-blur-sm" onClick={() => !isSubmitting && onClose()}></div>
      <div className="bg-white rounded-2xl shadow-xl w-full max-w-lg flex flex-col relative transform transition-all duration-300 scale-100 translate-y-0">
        <div className="flex justify-between items-center p-6 border-b border-gray-100 shrink-0">
          <h3 className="text-xl  font-bold text-primary">
            {editingId ? `Sửa ${title}` : `Thêm ${title} Mới`}
          </h3>
          <button onClick={() => !isSubmitting && onClose()} className="text-gray-400 hover:text-gray-600 transition-colors p-1">
            <X size={20} />
          </button>
        </div>

        <div className="p-6 overflow-y-auto flex-1">
          <form id="attributeForm" onSubmit={onSubmit} className="space-y-4 py-2 font-sans">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Tên {title.toLowerCase()} *</label>
              <input
                name="name"
                value={formData.name}
                onChange={onChange}
                className="w-full px-3 py-2 border border-gray-300 rounded-luxury focus:ring-primary focus:border-primary outline-none transition-colors"
                placeholder={`Nhập tên ${title.toLowerCase()}...`}
              />
              {errors.name && <p className="text-danger text-xs mt-1">{errors.name}</p>}
            </div>
            {isBrand && (
              <>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Slug *</label>
                  <input
                    name="slug"
                    value={formData.slug}
                    onChange={onChange}
                    className="w-full px-3 py-2 border border-gray-300 rounded-luxury focus:ring-primary focus:border-primary outline-none transition-colors"
                    placeholder="Để trống để tự tạo từ tên"
                  />
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-1">Quốc gia *</label>
                  <select
                    name="originId"
                    value={formData.originId}
                    onChange={onChange}
                    className="w-full px-3 py-2 border border-gray-300 rounded-luxury focus:ring-primary focus:border-primary outline-none transition-colors bg-white"
                  >
                    <option value="">-- Chọn quốc gia --</option>
                    {origins.map((origin) => (
                      <option key={origin.id} value={origin.id}>{origin.countryName}</option>
                    ))}
                  </select>
                  {errors.originId && <p className="text-danger text-xs mt-1">{errors.originId}</p>}
                </div>
              </>
            )}
          </form>
        </div>

        <div className="p-6 border-t border-gray-100 flex justify-end gap-3 shrink-0">
          <Button type="button" variant="outline" onClick={() => !isSubmitting && onClose()}>Hủy</Button>
          <Button type="submit" form="attributeForm" isLoading={isSubmitting}>Lưu thông tin</Button>
        </div>
      </div>
    </div>
  );
}
