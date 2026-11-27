import { useState, useEffect } from 'react';
import HeroBanner from './components/HeroBanner';
import CategoryQuickSearch from './components/CategoryQuickSearch';
import ProductSection from './components/ProductSection';
import BlogSection from './components/BlogSection';
import ProductService from '../../services/ProductService';
import LoadingSpinner from '../../components/ui/LoadingSpinner';

const HomePage = () => {
  
  const [isLoading, setIsLoading] = useState(true);
  const [menWatches, setMenWatches] = useState([]);
  const [womenWatches, setWomenWatches] = useState([]);

  //get promiseAll ở homepage -> truyền propt xuống components
  const fetchTopSellingWatches = async () => {
    try {
      const [menResponse, womenResponse] = await Promise.all([
        ProductService.getTopSellingMenWatches(8),
        ProductService.getTopSellingWomenWatches(8),
      ]);
      setMenWatches(Array.isArray(menResponse?.data) ? menResponse.data : []);
      setWomenWatches(Array.isArray(womenResponse?.data) ? womenResponse.data : []);
    } catch (error) {
      console.error("Lỗi: ", error);
    } finally {
      setIsLoading(false);
    }
  };

  useEffect(() => {
    // Fetching synchronizes the home page with the product API.
    // eslint-disable-next-line react-hooks/set-state-in-effect
    fetchTopSellingWatches();
  }, []);

  return isLoading ? (
    <div className="flex justify-center items-center h-screen w-full bg-slate-50">
      <LoadingSpinner text="Đang tải sản phẩm..." />
    </div>
  ) : (
    <div className="w-full">
      <HeroBanner />
      <CategoryQuickSearch />
      
      {/* Đồng hồ nam bán chạy */}
      <ProductSection 
        title="Đồng Hồ Nam Bán Chạy" 
        products={menWatches} 
        viewAllLink="/products?watchTypeIds=type-01&size=12&page=0" 
        bgClass="bg-[#edf3f6]"
      />
      
      {/* Đồng hồ nữ bán chạy */}
      <ProductSection 
        title="Đồng Hồ Nữ Bán Chạy" 
        products={womenWatches} 
        viewAllLink="/products?watchTypeIds=type-02&size=12&page=0" 
        bgClass="bg-[#e1e9ee] border-y border-[#cbd7df]"
      />

      <BlogSection />
    </div>
  );
};

export default HomePage;
