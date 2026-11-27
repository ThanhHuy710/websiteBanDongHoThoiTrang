import { useCallback, useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import toast from 'react-hot-toast';
import BlogService from '../../../../services/BlogService';

// Hook xử lý module Quản lý blog: tải danh sách, tìm kiếm, phân trang, CRUD và trạng thái modal.
export default function useBlogManagement() {
  // State lưu danh sách bài viết, trạng thái tải và phân trang.
  const [blogs, setBlogs] = useState([]);
  const [loading, setLoading] = useState(true);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [searchParams, setSearchParams] = useSearchParams();
  const page = parseInt(searchParams.get('page') || '0', 10);
  const limit = parseInt(searchParams.get('limit') || '10', 10);
  const keyword = searchParams.get('keyword') || '';
  const [search, setSearch] = useState(keyword);

  // State quản lý modal và bài viết đang được thao tác.
  const [isFormModalOpen, setIsFormModalOpen] = useState(false);
  const [isDeleteModalOpen, setIsDeleteModalOpen] = useState(false);
  const [isDetailModalOpen, setIsDetailModalOpen] = useState(false);
  const [selectedBlog, setSelectedBlog] = useState(null);
  const [isSubmitting, setIsSubmitting] = useState(false);

  // Tải danh sách bài viết theo từ khóa và trang hiện tại.
  const fetchBlogs = useCallback(async () => {
    try {
      setLoading(true);
      const response = keyword
        ? await BlogService.searchBlogs(keyword, page, limit)
        : await BlogService.getAllBlogs(page, limit);
      const json = response.data?.success !== undefined ? response.data : response;
      if (json?.success) {
        const pageResult = json.data;
        setBlogs(Array.isArray(pageResult) ? pageResult : (pageResult?.data || []));
        setTotalPages(pageResult?.totalPages || 0);
        setTotalElements(pageResult?.totalElements || 0);
      }
    } catch {
      toast.error('Lỗi khi tải danh sách bài viết');
    } finally {
      setLoading(false);
    }
  }, [keyword, limit, page]);

  // Tải lại danh sách khi từ khóa hoặc phân trang thay đổi.
  useEffect(() => {
    // eslint-disable-next-line react-hooks/set-state-in-effect
    fetchBlogs();
  }, [fetchBlogs]);

  // Cập nhật từ khóa tìm kiếm và đưa phân trang về trang đầu.
  const handleSearch = (event) => {
    event.preventDefault();
    setSearchParams({ page: '0', limit: limit.toString(), keyword: search });
  };

  const setPage = (newPage) => setSearchParams({ page: newPage.toString(), limit: limit.toString(), keyword: search });
  const setLimit = (newLimit) => setSearchParams({ page: '0', limit: newLimit.toString(), keyword: search });

  // Mở form tạo mới hoặc chỉnh sửa bài viết.
  const openForm = (blog = null) => {
    setSelectedBlog(blog);
    setIsFormModalOpen(true);
  };

  // Mở modal xem chi tiết bài viết.
  const openDetail = (blog) => {
    setSelectedBlog(blog);
    setIsDetailModalOpen(true);
  };

  // Mở modal xác nhận xóa bài viết.
  const openDelete = (blog) => {
    setSelectedBlog(blog);
    setIsDeleteModalOpen(true);
  };

  // Xóa bài viết đã chọn và tải lại danh sách.
  const handleDelete = async () => {
    try {
      setIsSubmitting(true);
      const response = await BlogService.deleteBlog(selectedBlog.id);
      const isSuccess = response?.success !== undefined ? response.success : response?.data?.success;
      if (isSuccess) {
        toast.success('Xóa bài viết thành công');
        setIsDeleteModalOpen(false);
        fetchBlogs();
      }
    } catch (error) {
      toast.error(error.response?.data?.message || 'Lỗi khi xóa bài viết');
    } finally {
      setIsSubmitting(false);
    }
  };

  // Gửi dữ liệu tạo/cập nhật bài viết và tải lại danh sách.
  const handleSaveBlog = async (data) => {
    try {
      setIsSubmitting(true);
      const response = selectedBlog
        ? await BlogService.updateBlog(selectedBlog.id, data)
        : await BlogService.createBlog(data);
      const isSuccess = response?.success !== undefined ? response.success : response?.data?.success;
      if (isSuccess) {
        toast.success(selectedBlog ? 'Cập nhật thành công' : 'Thêm mới thành công');
        setIsFormModalOpen(false);
        fetchBlogs();
      }
    } catch (error) {
      toast.error(error.response?.data?.message || 'Có lỗi xảy ra');
    } finally {
      setIsSubmitting(false);
    }
  };

  return {
    // Dữ liệu hiển thị và phân trang
    blogs, loading, search, setSearch, page, setPage, limit, setLimit, totalPages, totalElements,
    // Trạng thái modal
    isFormModalOpen, setIsFormModalOpen, isDeleteModalOpen, setIsDeleteModalOpen,
    isDetailModalOpen, setIsDetailModalOpen, selectedBlog, isSubmitting,
    // Các hàm xử lý
    handleSearch, openForm, openDetail, openDelete, handleDelete, handleSaveBlog,
  };
}
