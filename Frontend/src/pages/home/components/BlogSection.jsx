import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { Calendar } from 'lucide-react';
import BlogService from '../../../services/BlogService';

const BlogSection = () => {
  const [blogs, setBlogs] = useState([]);

  useEffect(() => {
    const fetchBlogs = async () => {
      try {
        //mặc định lấy 3.
        const res = await BlogService.getAllBlogs(0, 3);
        const responseData = res?.data || res;
        let blogArray = [];
        if (responseData && responseData.data) {
          blogArray = Array.isArray(responseData.data) ? responseData.data : (responseData.data.data || []);
        }
        setBlogs(blogArray.slice(0, 3));
      } catch (error) {
        console.error("Lỗi tải blog:", error);
      }
    };
    fetchBlogs();
  }, []);

  if (blogs.length === 0) return null;

  return (
    <section className="py-12 md:py-16 bg-[#edf3f6]">
      <div className="container mx-auto px-4 max-w-7xl">
        <h2 className="text-2xl md:text-3xl  font-bold text-primary text-center mb-8 md:mb-12">
          Bài báo & Tin Tức
        </h2>

        <div className="grid md:grid-cols-3 gap-6 md:gap-8">
          {blogs.map((blog) => (
            <div key={blog.id} className="bg-white rounded-luxury overflow-hidden border border-gray-100 shadow-sm hover:shadow-card-hover transition-shadow duration-300 flex flex-col h-full">
              <Link to={`/blog/${blog.slug}`} className="block relative aspect-[16/10] overflow-hidden">
                <img
                  src={blog.thumbnail || '/watch.png'}
                  alt={blog.title}
                  className="w-full h-full object-cover hover:scale-105 transition-transform duration-500"
                  onError={(e) => { e.target.src = '/watch.png'; e.target.onerror = null; }}
                />
              </Link>
              <div className="p-5 flex flex-col flex-grow">
                <div className="flex items-center text-xs text-gray-400 font-sans mb-3">
                  <Calendar size={14} className="mr-1.5" />
                  {new Date(blog.createdAt).toLocaleDateString('vi-VN')}
                </div>
                <Link to={`/blog/${blog.slug}`}>
                  <h3 className=" text-base md:text-lg font-bold text-primary mb-2 hover:text-gold transition-colors line-clamp-2">
                    {blog.title}
                  </h3>
                </Link>
                {/* Lấy 1 đoạn content ngắn gọn để làm excerpt */}
                <p className="text-sm font-sans text-gray-500 line-clamp-3 mb-4" dangerouslySetInnerHTML={{ __html: blog.content }}></p>
                <div className="mt-auto">
                  <Link
                    to={`/blog/${blog.slug}`}
                    className="text-gold font-medium text-sm hover:text-primary transition-colors inline-flex items-center"
                  >
                    Đọc tiếp
                    <span className="ml-1 text-lg leading-none">&rarr;</span>
                  </Link>
                </div>
              </div>
            </div>
          ))}
        </div>

        <div className="flex justify-center mt-10 md:mt-12">
          <Link
            to="/tin-tuc"
            className="inline-block px-8 py-3 bg-white border border-primary text-primary font-sans font-medium rounded-luxury hover:bg-primary hover:text-white transition-colors duration-300"
          >
            Xem tất cả tin tức
          </Link>
        </div>
      </div>
    </section>
  );
};

export default BlogSection;
