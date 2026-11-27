import api from "../configs/axios";

const BlogService = {
  getAllBlogs: (page = 0, size = 10) => {
    return api.get(`/blogs?page=${page}&size=${size}`);
  },
  searchBlogs: (title = "", page = 0, size = 10) => {
    return api.get(`/blogs/search?title=${encodeURIComponent(title)}&page=${page}&size=${size}`);
  },
  getBlogBySlug: (slug) => {
    return api.get(`/blogs/${slug}`);
  },
  createBlog: (data) => {
    return api.post("/blogs", data);
  },
  updateBlog: (id, data) => {
    return api.put(`/blogs/${id}`, data);
  },
  deleteBlog: (id) => {
    return api.delete(`/blogs/${id}`);
  }
};

export default BlogService;
