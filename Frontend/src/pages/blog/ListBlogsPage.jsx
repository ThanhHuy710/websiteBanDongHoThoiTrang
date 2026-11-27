import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { Calendar, Search, ChevronLeft, ChevronRight, ArrowRight } from 'lucide-react';
import BlogService from '../../services/BlogService';
import LoadingSpinner from '../../components/ui/LoadingSpinner';

const ListBlogsPage = () => {
  const [blogs, setBlogs] = useState([]);
  const [loading, setLoading] = useState(true);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(1);
  const [keyword, setKeyword] = useState('');
  const [searchInput, setSearchInput] = useState('');
  const size = 9; // Grid 3 cột, hiển thị 9 bài mỗi trang

  useEffect(() => {
    // Loading follows committed page/keyword state, not each search keystroke.
    // eslint-disable-next-line react-hooks/immutability
    fetchBlogs();
  // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [page, keyword]);

  const fetchBlogs = async () => {
    setLoading(true);
    try {
      const res = await BlogService.getAllBlogs(page, size, keyword);
      // Giả định backend trả về { data: { data: [...], totalPages: ... } } hoặc tương tự
      const data = res?.data?.data || res?.data || [];
      const tp = res?.data?.totalPages || 1;

      setBlogs(Array.isArray(data) ? data : []);
      setTotalPages(tp);
    } catch (error) {
      console.error("Lỗi tải danh sách blog:", error);
      setBlogs([]);
    } finally {
      setLoading(false);
    }
  };

  const handleSearch = (e) => {
    e.preventDefault();
    setKeyword(searchInput);
    setPage(0); // Reset về trang đầu khi tìm kiếm
  };

  const handlePrevPage = () => {
    if (page > 0) setPage(page - 1);
  };

  const handleNextPage = () => {
    if (page < totalPages - 1) setPage(page + 1);
  };

  return (
    <div className="bg-slate-50 min-h-screen py-10 md:py-16">
      <div className="container mx-auto px-4 max-w-7xl">
        {/* Header & Search */}
        <div className="flex flex-col md:flex-row justify-between items-center mb-12">
          <h1 className="text-3xl md:text-4xl  font-bold text-primary mb-6 md:mb-0">
            Tin Tức & Sự Kiện
          </h1>

          <form onSubmit={handleSearch} className="w-full md:w-1/3 relative">
            <input
              type="text"
              placeholder="Tìm kiếm bài viết..."
              value={searchInput}
              onChange={(e) => setSearchInput(e.target.value)}
              className="w-full pl-10 pr-4 py-2 border border-gray-200 rounded-luxury focus:outline-none focus:border-gold focus:ring-1 focus:ring-gold transition-colors font-sans"
            />
            <button type="submit" className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400 hover:text-primary">
              <Search size={18} />
            </button>
          </form>
        </div>

        {/* Blog Grid */}
        {loading ? (
          <div className="flex justify-center items-center py-20">
            <LoadingSpinner text="Đang tải tin tức..." />
          </div>
        ) : blogs.length > 0 ? (
          <>
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-8 mb-12">
              {blogs.map((blog) => (
                <div key={blog.id} className="bg-white rounded-luxury overflow-hidden shadow-card hover:shadow-card-hover transition-all duration-300 hover:-translate-y-1 flex flex-col h-full border border-gray-100">
                  <Link to={`/blog/${blog.slug}`} className="block aspect-[16/10] overflow-hidden bg-gray-50 relative group">
                    <img
                      src={blog.thumbnail || '/watch.png'}
                      alt={blog.title}
                      className="w-full h-full object-cover transition-transform duration-500 group-hover:scale-105"
                      onError={(e) => { e.target.src = '/watch.png'; e.target.onerror = null; }}
                    />
                  </Link>
                  <div className="p-6 flex flex-col flex-grow">
                    <div className="flex items-center text-xs text-gray-500 font-sans mb-3 gap-4">
                      <div className="flex items-center">
                        <Calendar size={14} className="mr-1" />
                        {new Date(blog.createdAt).toLocaleDateString('vi-VN')}
                      </div>
                    </div>
                    <Link to={`/blog/${blog.slug}`}>
                      <h3 className="text-xl  font-semibold text-primary mb-3 line-clamp-2 hover:text-gold transition-colors">
                        {blog.title}
                      </h3>
                    </Link>
                    <p className="text-gray-500 font-sans text-sm line-clamp-3 mb-4 flex-grow">
                      {blog.summary || 'Nhấn để xem chi tiết bài viết này.'}
                    </p>
                    <Link
                      to={`/blog/${blog.slug}`}
                      className="inline-flex items-center text-sm font-sans font-medium text-gold hover:text-primary transition-colors mt-auto"
                    >
                      Đọc tiếp <ArrowRight size={16} className="ml-1" />
                    </Link>
                  </div>
                </div>
              ))}
            </div>

            {/* Pagination */}
            {totalPages > 1 && (
              <div className="flex justify-center items-center gap-4 mt-8">
                <button
                  onClick={handlePrevPage}
                  disabled={page === 0}
                  className={`p-2 rounded-luxury border transition-colors ${page === 0 ? 'border-gray-200 text-gray-400 cursor-not-allowed' : 'border-primary text-primary hover:bg-primary hover:text-white'}`}
                >
                  <ChevronLeft size={20} />
                </button>
                <span className="font-sans text-primary font-medium">
                  Trang {page + 1} / {totalPages}
                </span>
                <button
                  onClick={handleNextPage}
                  disabled={page === totalPages - 1}
                  className={`p-2 rounded-luxury border transition-colors ${page === totalPages - 1 ? 'border-gray-200 text-gray-400 cursor-not-allowed' : 'border-primary text-primary hover:bg-primary hover:text-white'}`}
                >
                  <ChevronRight size={20} />
                </button>
              </div>
            )}
          </>
        ) : (
          <div className="text-center py-20 bg-white rounded-luxury border border-gray-100 shadow-sm">
            <h3 className="text-xl  text-primary mb-2">Không tìm thấy bài viết nào</h3>
            <p className="text-gray-500 font-sans">Vui lòng thử nghiệm từ khóa khác.</p>
          </div>
        )}
      </div>
    </div>
  );
};

export default ListBlogsPage;
