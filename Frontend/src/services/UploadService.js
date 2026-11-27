import api from '../configs/axios';

const UploadService = {
  /**
   * Upload một file ảnh lên Cloudinary thông qua Backend API
   * 
   * @param {File} file File hình ảnh cần tải lên
   * @param {String} folderName Thư mục lưu trữ trên Cloudinary (vd: 'avatars', 'products')
   * @returns {Promise<String>} Chuỗi URL an toàn của hình ảnh
   */
  uploadImage: async (file, folderName = 'general') => {
    try {
      const formData = new FormData();
      formData.append('file', file);
      formData.append('folder', folderName);

      const response = await api.post('/uploads', formData, {
        headers: {
          'Content-Type': 'multipart/form-data',
        },
      });

      return response?.data ?? response?.result ?? response;
    } catch (error) {
      console.error('Lỗi khi tải ảnh lên:', error);
      throw error;
    }
  },

  uploadUserImage: async (userId, file) => {
    try {
      const formData = new FormData();
      formData.append('file', file);

      const response = await api.post(`/uploads/user-img/${userId}`, formData, {
        headers: {
          'Content-Type': 'multipart/form-data',
        },
      });

      return response?.data ?? response?.result ?? response;
    } catch (error) {
      console.error('Lỗi khi tải ảnh đại diện lên:', error);
      throw error;
    }
  },

  uploadProductImage: async (variantId, file) => {
    try {
      const formData = new FormData();
      formData.append('file', file);

      const response = await api.post(`/uploads/product-img/${variantId}`, formData, {
        headers: {
          'Content-Type': 'multipart/form-data',
        },
      });

      return response?.data ?? response?.result ?? response;
    } catch (error) {
      console.error('Lỗi khi tải ảnh sản phẩm lên:', error);
      throw error;
    }
  },

  uploadArticleImage: async (articleId, file) => {
    try {
      const formData = new FormData();
      formData.append('file', file);

      const response = await api.post(`/uploads/article-img/${articleId}`, formData, {
        headers: {
          'Content-Type': 'multipart/form-data',
        },
      });

      return response?.data ?? response?.result ?? response;
    } catch (error) {
      console.error('Lỗi khi tải ảnh bài viết lên:', error);
      throw error;
    }
  }
};

export default UploadService;
