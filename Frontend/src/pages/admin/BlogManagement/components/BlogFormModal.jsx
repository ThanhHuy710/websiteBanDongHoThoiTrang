import { useEffect, useState } from 'react';
import Modal from '../../../../components/ui/Modal';
import Button from '../../../../components/ui/Button';
import { ImagePlus, Loader2 } from 'lucide-react';
import imageCompression from 'browser-image-compression';
import UploadService from '../../../../services/UploadService';
import toast from 'react-hot-toast';

//form thêm sửa
export default function BlogFormModal({ isOpen, onClose, blog, onSave, isSubmitting }) {
  const [formData, setFormData] = useState({ title: '', content: '', thumbnail: '' });
  const [errors, setErrors] = useState({});
  const [isUploading, setIsUploading] = useState(false);
  
  const titleValue = formData.title;
  const thumbnailValue = formData.thumbnail;
  
  const generateSlugPreview = (text) => {
    return text.toString().toLowerCase()
      .replace(/\s+/g, '-')
      .replace(/[^\w-]+/g, '')
      .replace(/--+/g, '-')
      .replace(/^-+/, '')
      .replace(/-+$/, '');
  };

  useEffect(() => {
    if (isOpen) {
      if (blog) {
        // Đồng bộ dữ liệu khi chuyển giữa chế độ thêm và sửa.
        // eslint-disable-next-line react-hooks/set-state-in-effect
        setFormData({
          title: blog.title,
          content: blog.content,
          thumbnail: blog.thumbnail || ''
        });
      } else {
        setFormData({
          title: '',
          content: '',
          thumbnail: ''
        });
      }
      setErrors({});
    }
  }, [isOpen, blog]);

  const handleChange = (event) => {
    const { name, value } = event.target;
    setFormData((current) => ({ ...current, [name]: value }));
    setErrors((current) => ({ ...current, [name]: undefined }));
  };

  const handleImageUpload = async (e) => {
    const file = e.target.files[0];
    if (!file) return;

    if (!file.type.startsWith('image/')) {
      toast.error('Vui lòng chọn file hình ảnh');
      return;
    }

    try {
      setIsUploading(true);
      
      const options = {
        maxSizeMB: 1,
        maxWidthOrHeight: 1280,
        useWebWorker: true,
      };
      
      const compressedFile = await imageCompression(file, options);
      
      let url = '';
      if (blog && blog.id) {
        url = await UploadService.uploadArticleImage(blog.id, compressedFile);
      } else {
        url = await UploadService.uploadImage(compressedFile, 'watch_store/articles');
      }
      
      setFormData((current) => ({ ...current, thumbnail: url }));
      toast.success('Tải ảnh lên thành công!');
    } catch (error) {
      toast.error('Lỗi khi tải ảnh lên. Vui lòng thử lại.');
      console.error(error);
    } finally {
      setIsUploading(false);
      e.target.value = ''; // Reset input
    }
  };

  // VALIDATE FORM: Kiểm tra tiêu đề và nội dung bài viết trước khi lưu.
  const onSubmit = (event) => {
    event.preventDefault();
    const validationErrors = {};
    if (!formData.title.trim()) validationErrors.title = 'Tiêu đề không được để trống';
    if (!formData.content.trim()) validationErrors.content = 'Nội dung không được để trống';
    if (Object.keys(validationErrors).length > 0) {
      setErrors(validationErrors);
      return;
    }
    onSave(formData);
  };

  return (
    <Modal
      isOpen={isOpen}
      onClose={() => !isSubmitting && onClose()}
      title={blog ? "Cập nhật bài viết" : "Thêm bài viết mới"}
    >
      <form onSubmit={onSubmit} className="mt-4 space-y-4">
        <div>
          <label className="block text-sm font-medium text-gray-700 mb-1">Tiêu đề *</label>
          <input
            name="title"
            value={formData.title}
            onChange={handleChange}
            className={`w-full py-2.5 px-3 border rounded-lg focus:outline-none focus:ring-1 transition-all ${
              errors.title ? 'border-red-500 focus:border-red-500 focus:ring-red-500' : 'border-gray-300 focus:border-primary focus:ring-primary'
            }`}
            placeholder="Nhập tiêu đề bài viết"
          />
          {errors.title && <p className="text-red-500 text-xs mt-1">{errors.title}</p>}
        </div>

        <div>
          <label className="block text-sm font-medium text-gray-700 mb-1">Slug (Preview)</label>
          <input
            readOnly
            value={generateSlugPreview(titleValue)}
            className="w-full py-2.5 px-3 border border-gray-200 bg-gray-50 rounded-lg text-gray-500 text-sm cursor-not-allowed"
          />
        </div>

        <div>
          <label className="block text-sm font-medium text-gray-700 mb-1">Ảnh thu nhỏ (Thumbnail)</label>
          <div className="mt-1 flex items-center gap-4">
            <div className="relative w-32 h-20 rounded-lg border-2 border-dashed border-gray-300 overflow-hidden bg-gray-50 flex items-center justify-center group">
              {thumbnailValue ? (
                <img src={thumbnailValue} alt="Thumbnail preview" className="w-full h-full object-cover" />
              ) : (
                <ImagePlus className="w-6 h-6 text-gray-400 group-hover:text-primary transition-colors" />
              )}
              
              {isUploading && (
                <div className="absolute inset-0 bg-white/70 flex items-center justify-center backdrop-blur-sm">
                  <Loader2 className="w-5 h-5 text-primary animate-spin" />
                </div>
              )}
            </div>
            
            <div className="flex-1">
              <label className="cursor-pointer inline-flex items-center px-4 py-2 bg-white border border-gray-300 rounded-md font-semibold text-xs text-gray-700 uppercase tracking-widest shadow-sm hover:bg-gray-50 focus:outline-none focus:ring-2 focus:ring-primary focus:ring-offset-2 disabled:opacity-25 transition-all">
                Chọn ảnh
                <input 
                  type="file" 
                  className="hidden" 
                  accept="image/*"
                  onChange={handleImageUpload}
                  disabled={isUploading || isSubmitting}
                />
              </label>
              <p className="mt-2 text-xs text-gray-500">
                JPG, PNG, GIF (Tối đa 1MB). Kích thước khuyên dùng: 16:9
              </p>
            </div>
          </div>
        </div>

        <div>
          <label className="block text-sm font-medium text-gray-700 mb-1">Nội dung *</label>
          <textarea
            name="content"
            value={formData.content}
            onChange={handleChange}
            rows={10}
            className={`w-full py-2.5 px-3 border rounded-lg focus:outline-none focus:ring-1 transition-all resize-none ${
              errors.content ? 'border-red-500 focus:border-red-500 focus:ring-red-500' : 'border-gray-300 focus:border-primary focus:ring-primary'
            }`}
            placeholder="Nhập nội dung bài viết..."
          />
          {errors.content && <p className="text-red-500 text-xs mt-1">{errors.content}</p>}
        </div>

        <div className="flex justify-end gap-3 pt-4 border-t border-gray-100">
          <Button type="button" variant="outline" onClick={onClose} disabled={isSubmitting}>
            Hủy bỏ
          </Button>
          <Button type="submit" variant="primary" isLoading={isSubmitting}>
            {blog ? 'Lưu thay đổi' : 'Tạo mới'}
          </Button>
        </div>
      </form>
    </Modal>
  );
}
