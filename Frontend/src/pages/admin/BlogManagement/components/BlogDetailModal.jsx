import Modal from '../../../../components/ui/Modal';
import Button from '../../../../components/ui/Button';
import {Calendar, User, Eye } from 'lucide-react';

//form hiển thị chi tiết
export default function BlogDetailModal({ isOpen, onClose, blog }) {
  if (!blog) return null;

  return (
    <Modal
      isOpen={isOpen}
      onClose={onClose}
      title="Chi tiết bài viết"
    >
      <div className="py-2 space-y-6 text-gray-700 font-sans max-h-[75vh] overflow-y-auto custom-scrollbar pr-2">

        {/* Header section */}
        <div className="space-y-4 pb-4 border-b border-gray-100">
          <h2 className="text-2xl  font-bold text-primary leading-tight">
            {blog.title}
          </h2>

          <div className="flex flex-wrap items-center gap-4 text-sm text-gray-500 font-medium">
            <div className="flex items-center gap-1.5">
              <User size={16} />
              <span>{blog.user?.fullName || 'Admin'}</span>
            </div>
            <div className="flex items-center gap-1.5">
              <Calendar size={16} />
              <span>{new Date(blog.createdAt).toLocaleDateString('vi-VN')}</span>
            </div>
            {blog.viewCount !== undefined && (
              <div className="flex items-center gap-1.5">
                <Eye size={16} />
                <span>{blog.viewCount} lượt xem</span>
              </div>
            )}
          </div>
        </div>

        {/* Thumbnail */}
        {blog.thumbnail && (
          <div className="w-full h-64 md:h-80 bg-gray-50 rounded-xl overflow-hidden border border-gray-100 flex items-center justify-center">
            <img
              src={blog.thumbnail}
              alt={blog.title}
              className="w-full h-full object-cover"
              onError={(e) => { e.target.onerror = null; e.target.src = '/placeholder.png'; }}
            />
          </div>
        )}

        {/* Content */}
        <div className="prose prose-sm md:prose-base max-w-none text-gray-800 font-sans leading-relaxed">
          {blog.content ? (
            <div dangerouslySetInnerHTML={{ __html: blog.content }} />
          ) : (
            <div className="text-gray-400 italic text-center py-10">
              Nội dung trống
            </div>
          )}
        </div>
      </div>

      <div className="mt-6 flex justify-end">
        <Button onClick={onClose} variant="outline">Đóng lại</Button>
      </div>
    </Modal>
  );
}
