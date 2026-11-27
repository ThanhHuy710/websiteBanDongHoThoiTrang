import ProductCard from '../../../components/ui/ProductCard';
import { Link } from 'react-router-dom';
import { ArrowRight } from 'lucide-react';

const ProductSection = ({ title, products, viewAllLink, bgClass = "bg-white" }) => {
  return (
    <section className={`py-12 md:py-16 ${bgClass}`}>
      <div className="container mx-auto px-4 max-w-7xl">
        <div className="flex justify-between items-end mb-8 md:mb-10">
          <h2 className="text-2xl md:text-3xl  font-bold text-primary relative inline-block">
            {title}
            <div className="absolute -bottom-2 left-0 w-1/2 h-1 bg-gold"></div>
          </h2>

          {viewAllLink && (
            <Link
              to={viewAllLink}
              className="hidden md:flex items-center text-sm font-sans font-medium text-primary hover:text-gold transition-colors group"
            >
              Xem tất cả <ArrowRight size={16} className="ml-1 group-hover:translate-x-1 transition-transform" />
            </Link>
          )}
        </div>

        <div className="grid grid-cols-2 md:grid-cols-4 md:gap-6 gap-3">
          {products.map(product => (
            <ProductCard key={product.id} product={product} />
          ))}
        </div>

        {viewAllLink && (
          <div className="mt-8 text-center md:hidden">
            <Link
              to={viewAllLink}
              className="inline-flex items-center justify-center border border-primary text-primary px-6 py-2.5 rounded-luxury font-sans text-sm font-medium hover:bg-primary hover:text-white transition-colors w-full"
            >
              Xem tất cả {title.toLowerCase()}
            </Link>
          </div>
        )}
      </div>
    </section>
  );
};

export default ProductSection;
