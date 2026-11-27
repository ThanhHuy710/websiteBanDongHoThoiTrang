import { Star, ShoppingCart } from 'lucide-react';
import { Link } from 'react-router-dom';

const ProductCard = ({ product }) => {
  // Định dạng tiền tệ VNĐ
  const formatPrice = (price) => {
    return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(price);
  };

  // Lấy dữ liệu từ variant đầu tiên (nếu có)
  const firstVariant = product.variants && product.variants.length > 0 ? product.variants[0] : null;
  const price = firstVariant ? firstVariant.listedPrice : (product.price || 0);
  const image = firstVariant && firstVariant.imageUrl ? firstVariant.imageUrl : (product.image || 'https://images.unsplash.com/photo-1524592094714-0f0654e20314?q=80&w=600&auto=format&fit=crop');
  const discount = product.discount || 0;
  const rating = product.rating || 5;
  const reviews = product.reviews || 0;

  return (
    <div className="bg-white rounded-luxury shadow-card hover:shadow-card-hover hover:-translate-y-1 transition-all duration-300 overflow-hidden group flex flex-col h-full">
      {/* Product Image */}
      <div className="relative aspect-square overflow-hidden bg-gray-50 p-4 flex items-center justify-center">
        {discount > 0 && (
          <div className="absolute top-3 left-3 bg-danger text-white text-xs font-bold px-2 py-1 rounded-sm z-10 shadow-sm">
            -{discount}%
          </div>
        )}
        <Link to={`/product/${product.id}`} className="block w-full h-full">
          <img
            src={image}
            alt={product.name}
            className="w-full h-full object-contain group-hover:scale-105 transition-transform duration-500 mix-blend-multiply"
            onError={(e) => { e.target.src = '/watch.png'; e.target.onerror = null; }}
          />
        </Link>
        {/* Quick Add to Cart button */}
        <button className="absolute bottom-3 right-3 bg-primary text-white p-2.5 rounded-full shadow-lg opacity-0 group-hover:opacity-100 translate-y-4 group-hover:translate-y-0 transition-all duration-300 hover:bg-gold focus:outline-none">
          <ShoppingCart size={18} />
        </button>
      </div>

      {/* Product Info */}
      <div className="p-4 flex flex-col flex-grow">
        <div className="flex items-center mb-1 text-gold">
          {[...Array(5)].map((_, index) => (
            <Star key={index} size={14} className={index < rating ? "fill-gold" : "text-gray-300"} />
          ))}
          <span className="text-xs text-gray-500 font-sans ml-1">({reviews})</span>
        </div>

        <Link to={`/product/${product.id}`} className="block mb-2">
          <h3 className="text-sm md:text-base  font-semibold text-primary line-clamp-2 hover:text-gold transition-colors leading-snug">
            {product.name}
          </h3>
        </Link>

        <div className="mt-auto">
          {discount > 0 ? (
            <div className="flex flex-col">
              <span className="text-xs md:text-sm font-sans text-gray-400 line-through">
                {formatPrice(product.originalPrice || price)}
              </span>
              <span className="text-sm md:text-base font-sans font-bold text-danger">
                {formatPrice(price)}
              </span>
            </div>
          ) : (
            <span className="text-sm md:text-base font-sans font-bold text-danger">
              {formatPrice(price)}
            </span>
          )}
        </div>
      </div>
    </div>
  );
};

export default ProductCard;
