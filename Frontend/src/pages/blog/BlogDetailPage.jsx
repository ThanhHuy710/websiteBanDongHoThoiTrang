import { useState, useEffect } from 'react';
import { useParams, Link } from 'react-router-dom';
import { Calendar, User, ArrowLeft } from 'lucide-react';
import BlogService from '../../services/BlogService';
import LoadingSpinner from '../../components/ui/LoadingSpinner';

const BlogDetailPage = () => {
  const { slug } = useParams();
  const [blog, setBlog] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchBlogDetail = async () => {
      try {
        const res = await BlogService.getBlogBySlug(slug);
        if (res?.data) {
          setBlog(res.data);
        }
      } catch (error) {
        console.error("Lỗi tải chi tiết blog:", error);
      } finally {
        setLoading(false);
      }
    };
    fetchBlogDetail();
  }, [slug]);

  if (loading) {
    return (
      <div className="flex justify-center items-center h-screen">
        <LoadingSpinner text="Đang tải tin tức..." />
      </div>
    );
  }

  if (!blog) {
    return (
      <div className="container mx-auto px-4 py-20 text-center">
        <h2 className="text-2xl  text-primary mb-4">Không tìm thấy bài viết</h2>
        <Link to="/" className="text-gold hover:underline">Quay về trang chủ</Link>
      </div>
    );
  }

  return (
    <div className="bg-slate-50 min-h-screen py-10 md:py-16">
      <div className="container mx-auto px-4 max-w-4xl">
        <Link
          to="/"
          className="inline-flex items-center text-gray-500 hover:text-primary mb-6 transition-colors"
        >
          <ArrowLeft size={20} className="mr-2" />
          Quay lại trang chủ
        </Link>

        <article className="bg-white rounded-luxury shadow-sm overflow-hidden border border-gray-100">
          {blog.thumbnail && (
            <div className="w-full aspect-[21/9] overflow-hidden">
              <img
                src={blog.thumbnail}
                alt={blog.title}
                className="w-full h-full object-cover"
                onError={(e) => {
                  e.target.src = "/watch.png";
                  e.target.onerror = null;
                }}
              />
            </div>
          )}

          <div className="p-6 md:p-10">
            <h1 className="text-3xl md:text-4xl  font-bold text-primary mb-4 leading-tight">
              {blog.title}
            </h1>

            <div className="flex flex-wrap items-center text-sm text-gray-500 font-sans mb-8 pb-6 border-b border-gray-100 gap-4">
              <div className="flex items-center">
                <Calendar size={16} className="mr-2" />
                {new Date(blog.createdAt).toLocaleDateString("vi-VN")}
              </div>
              {blog.user && (
                <div className="flex items-center">
                  <User size={16} className="mr-2" />
                  {blog.user.fullName || blog.user.username}
                </div>
              )}
            </div>
            <div className="mb-6">
              {blog.id == "blog-uuid-1" && (
                <iframe
                  width="100%"
                  height="400"
                  src="https://www.youtube.com/embed/rGwpqxPJEHk?si=zqhBiTxRBOqKuQE3"
                  title="YouTube video player"
                  frameborder="0"
                  allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share"
                  referrerpolicy="strict-origin-when-cross-origin"
                  allowfullscreen
                ></iframe>
              )}
            </div>
            <pre className="whitespace-pre-wrap font-sans">{blog.content}</pre>
          </div>
        </article>
      </div>
    </div>
  );
};

export default BlogDetailPage;
