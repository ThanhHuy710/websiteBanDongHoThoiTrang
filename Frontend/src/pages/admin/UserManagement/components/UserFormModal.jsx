import { useEffect, useState } from 'react';
import Modal from '../../../../components/ui/Modal';
import Button from '../../../../components/ui/Button';
import UploadService from '../../../../services/UploadService';
import imageCompression from 'browser-image-compression';
import { toast } from 'react-hot-toast';
import { Camera } from 'lucide-react';
import LoadingSpinner from '../../../../components/ui/LoadingSpinner';

export default function UserFormModal({ isOpen, onClose, user, onSave, isSubmitting, branches }) {
  const [formData, setFormData] = useState({
    username: '', fullName: '', email: '', phoneNumber: '', avatarUrl: '',
    gender: '', dateOfBirth: '', branchId: '', role: 'CUSTOMER'
  });
  const [errors, setErrors] = useState({});
  const [isUploading, setIsUploading] = useState(false);
  const currentAvatar = formData.avatarUrl;

  useEffect(() => {
    if (isOpen) {
      if (user) {
        // Đồng bộ dữ liệu khi chuyển giữa chế độ thêm và sửa.
        // eslint-disable-next-line react-hooks/set-state-in-effect
        setFormData({
          username: user.username || '',
          fullName: user.fullName || '',
          email: user.email || '',
          phoneNumber: user.phoneNumber || '',
          avatarUrl: user.avatarUrl || '',
          gender: user.gender || '',
          dateOfBirth: user.dateOfBirth ? user.dateOfBirth.substring(0, 10) : '',
          branchId: user.branch?.id || '',
          role: user.role || 'CUSTOMER'
        });
      }
      setErrors({});
    }
  }, [isOpen, user]);

  const handleChange = (event) => {
    const { name, value } = event.target;
    setFormData((current) => ({ ...current, [name]: value }));
    setErrors((current) => ({ ...current, [name]: undefined }));
  };

  // VALIDATE FORM: Kiểm tra thông tin tài khoản, vai trò và chi nhánh trước khi lưu.
  const handleSubmit = (event) => {
    event.preventDefault();
    const validationErrors = {};
    if (!formData.username.trim()) validationErrors.username = 'Vui lòng nhập tên đăng nhập';
    if (!formData.fullName.trim()) validationErrors.fullName = 'Vui lòng nhập họ tên';
    if (!formData.email.trim()) {
      validationErrors.email = 'Vui lòng nhập email';
    } else if (!/\S+@\S+\.\S+/.test(formData.email.trim())) {
      validationErrors.email = 'Email không hợp lệ';
    }
    if (!formData.phoneNumber.trim()) validationErrors.phoneNumber = 'Vui lòng nhập SĐT';
    if (!formData.role) validationErrors.role = 'Vui lòng chọn vai trò';
    if (['STAFF', 'ADMIN'].includes(formData.role) && !formData.branchId) {
      validationErrors.branchId = 'Vui lòng chọn chi nhánh';
    }
    if (Object.keys(validationErrors).length > 0) {
      setErrors(validationErrors);
      return;
    }
    onSave(formData);
  };

  const handleAvatarChange = async (e) => {
    const file = e.target.files[0];
    if (!file) return;

    try {
      setIsUploading(true);
      const options = {
        maxSizeMB: 1,
        maxWidthOrHeight: 1024,
        useWebWorker: true,
      };
      
      const compressedFile = await imageCompression(file, options);
      
      const url = await UploadService.uploadImage(compressedFile, 'watch_store/avatars');
      
      setFormData((current) => ({ ...current, avatarUrl: url }));
      toast.success('Tải ảnh lên thành công!');
    } catch (error) {
      console.error(error);
      toast.error('Lỗi khi tải ảnh lên');
    } finally {
      setIsUploading(false);
    }
  };

  if (!user) return null;

  return (
    <Modal isOpen={isOpen} onClose={() => !isSubmitting && onClose()} title="Cập nhật Người Dùng">
      <form onSubmit={handleSubmit} className="py-2 space-y-4 font-sans">
        <div className="grid grid-cols-2 gap-4">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Tên đăng nhập (Username) *</label>
            <input
              name="username"
              value={formData.username}
              onChange={handleChange}
              className="w-full px-3 py-2 border border-gray-300 rounded-luxury focus:ring-primary focus:border-primary"
              placeholder="VD: nguyenvanA"
              disabled={!!user}
            />
            {errors.username && <p className="text-danger text-xs mt-1">{errors.username}</p>}
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Họ tên *</label>
            <input
              name="fullName"
              value={formData.fullName}
              onChange={handleChange}
              className="w-full px-3 py-2 border border-gray-300 rounded-luxury focus:ring-primary focus:border-primary"
              placeholder="VD: Nguyễn Văn A"
            />
            {errors.fullName && <p className="text-danger text-xs mt-1">{errors.fullName}</p>}
          </div>
        </div>

        <div className="grid grid-cols-2 gap-4">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Email *</label>
            <input
              type="email"
              name="email"
              value={formData.email}
              onChange={handleChange}
              className="w-full px-3 py-2 border border-gray-300 rounded-luxury focus:ring-primary focus:border-primary"
              placeholder="example@gmail.com"
            />
            {errors.email && <p className="text-danger text-xs mt-1">{errors.email}</p>}
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Số điện thoại *</label>
            <input
              name="phoneNumber"
              value={formData.phoneNumber}
              onChange={handleChange}
              className="w-full px-3 py-2 border border-gray-300 rounded-luxury focus:ring-primary focus:border-primary"
              placeholder="VD: 0901234567"
            />
            {errors.phoneNumber && <p className="text-danger text-xs mt-1">{errors.phoneNumber}</p>}
          </div>
        </div>

        <div>
          <label className="block text-sm font-medium text-gray-700 mb-2">Ảnh đại diện</label>
          <div className="flex items-center gap-4">
            <div className="relative w-16 h-16 rounded-full overflow-hidden bg-slate-100 border border-gray-300 flex-shrink-0">
              {isUploading ? (
                <div className="absolute inset-0 flex items-center justify-center bg-white/70">
                  <LoadingSpinner size="sm" />
                </div>
              ) : null}
              {currentAvatar ? (
                <img src={currentAvatar} alt="Avatar" className="w-full h-full object-cover" />
              ) : (
                <div className="w-full h-full flex justify-center items-center text-gray-400">
                  <Camera size={24} />
                </div>
              )}
            </div>
            
            <div className="flex-1">
              <input 
                type="file" 
                accept="image/*" 
                onChange={handleAvatarChange}
                className="block w-full text-sm text-gray-500 file:mr-4 file:py-2 file:px-4 file:rounded-full file:border-0 file:text-sm file:font-semibold file:bg-primary/10 file:text-primary hover:file:bg-primary/20 cursor-pointer"
              />
              <p className="text-xs text-gray-400 mt-1">Định dạng JPG, PNG. Tối đa 1MB (Tự động nén).</p>
            </div>
            
          </div>
        </div>

        <div className="grid grid-cols-2 gap-4">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Giới tính</label>
            <select
              name="gender"
              value={formData.gender}
              onChange={handleChange}
              className="w-full px-3 py-2 border border-gray-300 rounded-luxury focus:ring-primary focus:border-primary"
            >
              <option value="">-- Chọn giới tính --</option>
              <option value="Male">Nam</option>
              <option value="Female">Nữ</option>
              <option value="Other">Khác</option>
            </select>
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Ngày sinh</label>
            <input
              type="date"
              name="dateOfBirth"
              value={formData.dateOfBirth}
              onChange={handleChange}
              className="w-full px-3 py-2 border border-gray-300 rounded-luxury focus:ring-primary focus:border-primary"
            />
          </div>
        </div>

        <div className="grid grid-cols-2 gap-4">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Vai trò *</label>
            <select
              name="role"
              value={formData.role}
              onChange={handleChange}
              className="w-full px-3 py-2 border border-gray-300 rounded-luxury focus:ring-primary focus:border-primary"
            >
              <option value="CUSTOMER">User (Khách hàng)</option>
              <option value="STAFF">Staff (Nhân viên)</option>
              <option value="ADMIN">Admin (Quản trị viên)</option>
            </select>
            {errors.role && <p className="text-danger text-xs mt-1">{errors.role}</p>}
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Chi nhánh</label>
            <select
              name="branchId"
              value={formData.branchId}
              onChange={handleChange}
              className="w-full px-3 py-2 border border-gray-300 rounded-luxury focus:ring-primary focus:border-primary"
            >
              <option value="">-- Chọn chi nhánh --</option>
              {branches.map((b) => (
                <option key={b.id} value={b.id}>{b.name}</option>
              ))}
            </select>
            {errors.branchId && <p className="text-danger text-xs mt-1">{errors.branchId}</p>}
          </div>
        </div>

        <div className="flex justify-end gap-3 mt-6 pt-4 border-t border-gray-100">
          <Button type="button" variant="outline" onClick={onClose} disabled={isSubmitting}>Hủy</Button>
          <Button type="submit" isLoading={isSubmitting}>Lưu thông tin</Button>
        </div>
      </form>
    </Modal>
  );
}
