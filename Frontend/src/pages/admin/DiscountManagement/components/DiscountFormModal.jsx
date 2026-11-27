import { useState, useEffect } from 'react';
import Modal from '../../../../components/ui/Modal';
import Button from '../../../../components/ui/Button';
import DiscountService from '../../../../services/DiscountService';

export default function DiscountFormModal({ isOpen, onClose, discount, onSave, isSubmitting }) {
  const [formData, setFormData] = useState({
    code: '', typeId: '', discountValue: '', minOrderValue: '',
    maxDiscountAmount: '', description: '', startDate: '', endDate: ''
  });
  const [errors, setErrors] = useState({});
  const [discountTypes, setDiscountTypes] = useState([]);
  
  const startDate = formData.startDate;
  const typeId = formData.typeId;

  useEffect(() => {
    if (isOpen) {
      DiscountService.getDiscountTypes().then(res => {
        if (res?.success) setDiscountTypes(res.data);
      }).catch(err => console.error(err));
    }
  }, [isOpen]);

  useEffect(() => {
    if (isOpen) {
      if (discount) {
        const formatDate = (dateString) => {
          if (!dateString) return '';
          return new Date(dateString).toISOString().split('T')[0];
        };

        // Đồng bộ dữ liệu khi chuyển giữa chế độ thêm và sửa.
        // eslint-disable-next-line react-hooks/set-state-in-effect
        setFormData({
          code: discount.code,
          typeId: discount.type?.id || '',
          discountValue: discount.discountValue,
          minOrderValue: discount.minOrderValue || '',
          maxDiscountAmount: discount.maxDiscountAmount || '',
          description: discount.description || '',
          startDate: formatDate(discount.startDate),
          endDate: formatDate(discount.endDate)
        });
      } else {
        setFormData({
          code: '',
          typeId: '',
          discountValue: '',
          minOrderValue: '',
          maxDiscountAmount: '',
          description: '',
          startDate: '',
          endDate: ''
        });
      }
      setErrors({});
    }
  }, [isOpen, discount]);

  const handleChange = (event) => {
    const { name, value } = event.target;
    setFormData((current) => ({ ...current, [name]: value }));
    setErrors((current) => ({ ...current, [name]: undefined }));
  };

  // VALIDATE FORM: Kiểm tra mã, loại, giá trị và thời gian áp dụng giảm giá.
  const onSubmit = (event) => {
    event.preventDefault();
    const validationErrors = {};
    const selectedType = discountTypes.find((type) => type.id === typeId);
    if (!formData.code.trim()) validationErrors.code = 'Mã code không được để trống';
    if (!typeId) validationErrors.typeId = 'Loại mã giảm giá không được để trống';
    if (formData.discountValue === '') {
      validationErrors.discountValue = 'Giá trị giảm không được để trống';
    } else if (Number(formData.discountValue) < 1) {
      validationErrors.discountValue = 'Giá trị giảm phải lớn hơn 0';
    }
    if (selectedType?.code?.includes('MIN_ORDER')) {
      if (formData.minOrderValue === '') {
        validationErrors.minOrderValue = 'Giá trị đơn hàng tối thiểu không được để trống';
      } else if (Number(formData.minOrderValue) < 1) {
        validationErrors.minOrderValue = 'Giá trị phải lớn hơn 0';
      }
    }
    if (formData.maxDiscountAmount !== '' && Number(formData.maxDiscountAmount) < 1) {
      validationErrors.maxDiscountAmount = 'Giá trị phải lớn hơn 0';
    }
    if (!startDate) validationErrors.startDate = 'Ngày bắt đầu không được để trống';
    if (!formData.endDate) {
      validationErrors.endDate = 'Ngày kết thúc không được để trống';
    } else if (startDate && new Date(formData.endDate) < new Date(startDate)) {
      validationErrors.endDate = 'Ngày kết thúc phải sau hoặc bằng ngày bắt đầu';
    }
    if (Object.keys(validationErrors).length > 0) {
      setErrors(validationErrors);
      return;
    }

    const payload = {
      ...formData,
      discountValue: Number(formData.discountValue),
      minOrderValue: formData.minOrderValue ? Number(formData.minOrderValue) : null,
      maxDiscountAmount: formData.maxDiscountAmount ? Number(formData.maxDiscountAmount) : null
    };
    onSave(payload);
  };

  return (
    <Modal
      isOpen={isOpen}
      onClose={() => !isSubmitting && onClose()}
      title={discount ? "Cập nhật mã giảm giá" : "Thêm mã giảm giá mới"}
    >
      <form onSubmit={onSubmit} className="mt-4 space-y-4">
        <div>
          <label className="block text-sm font-medium text-gray-700 mb-1">Mã Code *</label>
          <input
            name="code"
            value={formData.code}
            onChange={handleChange}
            className={`w-full py-2.5 px-3 border rounded-lg focus:outline-none focus:ring-1 transition-all uppercase ${
              errors.code ? 'border-red-500 focus:border-red-500 focus:ring-red-500' : 'border-gray-300 focus:border-primary focus:ring-primary'
            }`}
            placeholder="Ví dụ: SUMMER2024"
          />
          {errors.code && <p className="text-red-500 text-xs mt-1">{errors.code}</p>}
        </div>

        <div>
          <label className="block text-sm font-medium text-gray-700 mb-1">Loại mã giảm giá *</label>
          <select
            name="typeId"
            value={formData.typeId}
            onChange={handleChange}
            className={`w-full py-2.5 px-3 border rounded-lg focus:outline-none focus:ring-1 transition-all ${
              errors.typeId ? 'border-red-500 focus:border-red-500 focus:ring-red-500' : 'border-gray-300 focus:border-primary focus:ring-primary'
            }`}
          >
            <option value="">-- Chọn loại giảm giá --</option>
            {discountTypes.map(type => (
              <option key={type.id} value={type.id}>{type.name}</option>
            ))}
          </select>
          {errors.typeId && <p className="text-red-500 text-xs mt-1">{errors.typeId}</p>}
        </div>

        <div>
          <label className="block text-sm font-medium text-gray-700 mb-1">
            {discountTypes.find(t => t.id === typeId)?.code?.includes('PERCENTAGE') ? 'Giá trị giảm (%) *' : 'Giá trị giảm (VNĐ) *'}
          </label>
          <input
            type="number"
            name="discountValue"
            value={formData.discountValue}
            onChange={handleChange}
            className={`w-full py-2.5 px-3 border rounded-lg focus:outline-none focus:ring-1 transition-all ${
              errors.discountValue ? 'border-red-500 focus:border-red-500 focus:ring-red-500' : 'border-gray-300 focus:border-primary focus:ring-primary'
            }`}
            placeholder="Ví dụ: 100000"
          />
          {errors.discountValue && <p className="text-red-500 text-xs mt-1">{errors.discountValue}</p>}
        </div>

        {discountTypes.find(t => t.id === typeId)?.code?.includes('MIN_ORDER') && (
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Giá trị đơn hàng tối thiểu (VNĐ) *</label>
            <input
              type="number"
              name="minOrderValue"
              value={formData.minOrderValue}
              onChange={handleChange}
              className={`w-full py-2.5 px-3 border rounded-lg focus:outline-none focus:ring-1 transition-all ${
                errors.minOrderValue ? 'border-red-500 focus:border-red-500 focus:ring-red-500' : 'border-gray-300 focus:border-primary focus:ring-primary'
              }`}
              placeholder="Ví dụ: 500000"
            />
            {errors.minOrderValue && <p className="text-red-500 text-xs mt-1">{errors.minOrderValue}</p>}
          </div>
        )}

        {discountTypes.find(t => t.id === typeId)?.code?.includes('PERCENTAGE') && (
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Số tiền giảm tối đa (VNĐ)</label>
            <input
              type="number"
              name="maxDiscountAmount"
              value={formData.maxDiscountAmount}
              onChange={handleChange}
              className="w-full py-2.5 px-3 border border-gray-300 rounded-lg focus:outline-none focus:border-primary focus:ring-1 focus:ring-primary transition-all"
              placeholder="Để trống nếu không giới hạn"
            />
            {errors.maxDiscountAmount && <p className="text-red-500 text-xs mt-1">{errors.maxDiscountAmount}</p>}
          </div>
        )}

        <div className="sm:col-span-2">
          <label className="block text-sm font-medium text-gray-700 mb-1">Mô tả (Tùy chọn)</label>
          <textarea
            name="description"
            value={formData.description}
            onChange={handleChange}
            rows={3}
            className="w-full py-2.5 px-3 border border-gray-300 rounded-lg focus:outline-none focus:border-primary focus:ring-1 focus:ring-primary transition-all"
            placeholder="Nhập mô tả hoặc điều kiện của mã giảm giá..."
          />
        </div>

        <div className="grid grid-cols-2 gap-4">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Từ ngày *</label>
            <input
              type="date"
              name="startDate"
              value={formData.startDate}
              onChange={handleChange}
              className={`w-full py-2.5 px-3 border rounded-lg focus:outline-none focus:ring-1 transition-all ${
                errors.startDate ? 'border-red-500 focus:border-red-500 focus:ring-red-500' : 'border-gray-300 focus:border-primary focus:ring-primary'
              }`}
            />
            {errors.startDate && <p className="text-red-500 text-xs mt-1">{errors.startDate}</p>}
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Đến ngày *</label>
            <input
              type="date"
              name="endDate"
              value={formData.endDate}
              onChange={handleChange}
              className={`w-full py-2.5 px-3 border rounded-lg focus:outline-none focus:ring-1 transition-all ${
                errors.endDate ? 'border-red-500 focus:border-red-500 focus:ring-red-500' : 'border-gray-300 focus:border-primary focus:ring-primary'
              }`}
            />
            {errors.endDate && <p className="text-red-500 text-xs mt-1">{errors.endDate}</p>}
          </div>
        </div>

        <div className="flex justify-end gap-3 pt-4 border-t border-gray-100">
          <Button type="button" variant="outline" onClick={onClose} disabled={isSubmitting}>
            Hủy bỏ
          </Button>
          <Button type="submit" variant="primary" isLoading={isSubmitting}>
            {discount ? 'Lưu thay đổi' : 'Tạo mới'}
          </Button>
        </div>
      </form>
    </Modal>
  );
}
