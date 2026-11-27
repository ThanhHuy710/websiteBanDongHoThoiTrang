import { useState, useEffect } from 'react';
import { useParams, Link } from 'react-router-dom';
import ProductService from '../../services/ProductService';
import LoadingSpinner from '../../components/ui/LoadingSpinner';
import Button from '../../components/ui/Button';
import { ShoppingCart, Heart, ShieldCheck } from 'lucide-react';
import toast from 'react-hot-toast';
import useCartStore from '../../store/useCartStore';
import { useAuth } from '../../contexts/AuthContext';
import Comments from './components/Comments';

const ACCESSORY_CATEGORY_ID =
  import.meta.env.VITE_ACCESSORY_CATEGORY_ID ||
  '86ba938a-9b26-4c4f-99ef-ee44e24f7ad0';

const ProductDetailPage = () => {
  const { id } = useParams();
  const { user } = useAuth();
  const { addToCart, isLoading: isCartLoading } = useCartStore();
  const [product, setProduct] = useState(null);
  const [isLoading, setIsLoading] = useState(true);
  const [selectedVariant, setSelectedVariant] = useState(null);
  const [quantity, setQuantity] = useState(1);

  useEffect(() => {
    const fetchProduct = async () => {
      try {
        setIsLoading(true);
        const response = await ProductService.getById(id);
        const data = response.data?.data || response.data;
        if (data) {
          setProduct(data);
          if (data.variants && data.variants.length > 0) {
            setSelectedVariant(data.variants[0]);
          }
        }
      } catch (error) {
        console.error("Lỗi khi tải sản phẩm:", error);
        toast.error("Không thể tải thông tin sản phẩm.");
      } finally {
        setIsLoading(false);
      }
    };
    fetchProduct();
  }, [id]);

  const formatPrice = (price) => {
    return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(price);
  };

  const handleAddToCart = () => {
    if (!selectedVariant) return;
    // Thêm vào giỏ không cần đăng nhập
    addToCart(
      user?.id || null,
      selectedVariant.id,
      quantity,
      // Truyền thêm thông tin hiển thị cho giỏ hàng khách
      {
        variantId: selectedVariant.id,
        productName: product.name,
        price: selectedVariant.listedPrice,
        imageUrl: selectedVariant.imageUrl || '',
        sku: selectedVariant.sku || '',
        colorScheme: selectedVariant.colorScheme || '',
        productId: product.id,
      }
    );
  };

  if (isLoading) {
    return (
      <div className="flex justify-center items-center h-screen w-full bg-slate-50">
        <LoadingSpinner text="Đang tải thông tin sản phẩm..." />
      </div>
    );
  }

  if (!product) {
    return (
      <div className="flex flex-col items-center justify-center h-screen bg-slate-50">
        <h2 className="text-2xl  text-primary mb-4">Không tìm thấy sản phẩm</h2>
        <Link to="/">
          <Button variant="primary">Quay về trang chủ</Button>
        </Link>
      </div>
    );
  }

  const currentPrice = selectedVariant ? selectedVariant.listedPrice : 0;
  const currentImage = selectedVariant?.imageUrl || 'https://images.unsplash.com/photo-1524592094714-0f0654e20314?q=80&w=600&auto=format&fit=crop';
  const isLowStock = selectedVariant && selectedVariant.quantity <= (selectedVariant.lowStockThreshold ?? 5);
  const isOutOfStock = selectedVariant && selectedVariant.quantity === 0;
  const isAccessory =
    product.category?.id === ACCESSORY_CATEGORY_ID ||
    product.category?.name?.trim().toLocaleLowerCase('vi-VN') === 'phụ kiện';

  return (
    <div className="bg-slate-50 min-h-screen py-10">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">

        {/* Breadcrumbs */}
        <div className="text-sm font-sans text-gray-500 mb-6">
          <Link to="/" className="hover:text-primary transition-colors">Trang chủ</Link>
          <span className="mx-2">/</span>
          <span className="hover:text-primary transition-colors cursor-pointer">{product.watchType?.name}</span>
          <span className="mx-2">/</span>
          <span className="text-primary font-medium">{product.brand?.name}</span>
        </div>

        <div className="bg-white rounded-luxury shadow-card overflow-hidden">
          <div className="grid grid-cols-1 md:grid-cols-2 gap-8 p-8">

            {/* Left Column: Image Gallery */}
            <div className="relative bg-gray-50 rounded-luxury flex items-center justify-center p-8 aspect-square">
              {isOutOfStock ? (
                <div className="absolute top-4 left-4 bg-gray-600 text-white text-sm font-bold px-3 py-1 rounded-sm z-10">
                  HẾT HÀNG
                </div>
              ) : isLowStock ? (
                <div className="absolute top-4 left-4 bg-danger text-white text-sm font-bold px-3 py-1 rounded-sm z-10">
                  SẮP HẾT HÀNG
                </div>
              ) : null}

              <img
                src={currentImage}
                alt={product.name}
                className="w-full h-full object-contain mix-blend-multiply"
                onError={(e) => { e.target.src = '/watch.png'; e.target.onerror = null; }}
              />
            </div>

            {/* Right Column: Product Info */}
            <div className="flex flex-col">
              <h2 className="text-gold  text-lg font-medium tracking-wider uppercase mb-2">
                {product.brand?.name}
              </h2>
              <h1 className="text-3xl md:text-4xl  font-bold text-primary mb-4 leading-tight">
                {product.name}
              </h1>

              <div className="text-3xl font-sans font-bold text-danger mb-6">
                {formatPrice(currentPrice)}
              </div>

              {/* Variants Selector */}
              {product.variants && product.variants.length > 0 && (
                <div className="mb-6">
                  <h3 className="text-sm font-sans font-semibold text-primary mb-3 uppercase tracking-wider">
                    Tùy chọn phiên bản
                  </h3>
                  <div className="flex flex-wrap gap-3">
                    {product.variants.map((variant) => (
                      <button
                        key={variant.id}
                        onClick={() => {
                          setSelectedVariant(variant);
                          setQuantity(1); // Reset quantity when variant changes
                        }}
                        className={`px-4 py-2 rounded-luxury border-2 transition-all font-sans text-sm ${selectedVariant?.id === variant.id
                          ? 'border-gold text-primary font-medium bg-yellow-50'
                          : 'border-gray-200 text-gray-600 hover:border-gold hover:text-primary'
                          }`}
                      >
                        {variant.colorScheme}
                      </button>
                    ))}
                  </div>
                  <p className="text-sm text-gray-500 mt-2">
                    Dây đeo: <span className="font-medium text-primary">{selectedVariant?.strapMaterial?.name}</span>
                  </p>
                </div>
              )}

              {/* Quantity & Actions */}
              <div className="mb-8 flex flex-wrap gap-4 items-end">
                <div>
                  <h3 className="text-sm font-sans font-semibold text-primary mb-3 uppercase tracking-wider">
                    Số lượng
                  </h3>
                  <div className="flex items-center border border-gray-300 rounded-luxury overflow-hidden w-32">
                    <button
                      onClick={() => setQuantity(Math.max(1, quantity - 1))}
                      className="px-4 py-2 bg-gray-50 hover:bg-gray-100 text-gray-600 transition-colors"
                      disabled={isOutOfStock}
                    >
                      -
                    </button>
                    <input
                      type="text"
                      value={quantity}
                      readOnly
                      className="w-full text-center font-sans font-medium text-primary bg-white py-2 focus:outline-none"
                    />
                    <button
                      onClick={() => setQuantity(Math.min(selectedVariant?.quantity || 1, quantity + 1))}
                      className="px-4 py-2 bg-gray-50 hover:bg-gray-100 text-gray-600 transition-colors"
                      disabled={isOutOfStock}
                    >
                      +
                    </button>
                  </div>
                  {selectedVariant && !isOutOfStock && (
                    <p className="text-xs text-gray-500 mt-2 font-sans">
                      Còn {selectedVariant.quantity} sản phẩm
                    </p>
                  )}
                </div>

                <Button
                  variant="danger"
                  className="h-[42px] w-full min-w-0 sm:mb-[26px] sm:w-auto sm:flex-1 sm:min-w-[200px]"
                  onClick={handleAddToCart}
                  disabled={isOutOfStock || isCartLoading}
                  isLoading={isCartLoading}
                >
                  <ShoppingCart className="w-5 h-5 mr-2" />
                  THÊM VÀO GIỎ
                </Button>

                <button className="h-[42px] px-4 border border-gray-300 rounded-luxury hover:bg-gray-50 text-gray-600 transition-colors mb-[26px]">
                  <Heart className="w-5 h-5" />
                </button>
              </div>

              {/* Commitments & Blog Link */}
              <div className="flex gap-4 border-t border-gray-200 py-6 mb-6">
                <Link to="/blog/huong-dan-chi-tiet-cach-kiem-tra-dong-ho-that-gia" className="flex-1 flex items-center justify-center gap-3 bg-slate-50 border border-primary text-primary hover:bg-primary hover:text-white transition-colors py-3 rounded-luxury font-medium  group">
                  <ShieldCheck className="w-5 h-5 text-gold group-hover:text-white transition-colors" />
                  <span>Hướng dẫn phân biệt đồng hồ Thật/Giả</span>
                </Link>
                <div className="flex-1 flex items-center justify-center gap-3 bg-slate-50 border border-gray-200 text-gray-600 py-3 rounded-luxury font-medium">
                  <ShieldCheck className="w-5 h-5 text-gold" />
                  <span>Bảo hành chính hãng {product.warrantyMonths} tháng</span>
                </div>
              </div>

            </div>
          </div>
        </div>

        {/* Product Details Section */}
        <div className="mt-8 grid grid-cols-1 lg:grid-cols-3 gap-8">
          <div className="lg:col-span-2">
            <div className="bg-white rounded-luxury shadow-card p-8">
              <h3 className="text-2xl  font-bold text-primary mb-6 border-b border-gray-100 pb-4">
                Mô tả sản phẩm
              </h3>
              <div className="font-sans text-gray-600 leading-relaxed space-y-4">
                <p>{product.detailedDescription}</p>
              </div>
            </div>
          </div>

          <div className="lg:col-span-1">
            <div className="bg-white rounded-luxury shadow-card p-8">
              <h3 className="text-xl  font-bold text-primary mb-6 border-b border-gray-100 pb-4">
                Thông số kỹ thuật
              </h3>
              <ul className="space-y-4 font-sans text-sm">
                <li className="flex justify-between">
                  <span className="text-gray-500">Thương hiệu</span>
                  <span className="font-medium text-primary text-right">{product.brand?.name}</span>
                </li>
                {!isAccessory && (
                  <>
                    <li className="flex justify-between">
                      <span className="text-gray-500">Loại máy</span>
                      <span className="font-medium text-primary text-right">{product.movementType?.name}</span>
                    </li>
                    <li className="flex justify-between">
                      <span className="text-gray-500">Kiểu dáng</span>
                      <span className="font-medium text-primary text-right">{product.dialShape?.name}</span>
                    </li>
                    <li className="flex justify-between">
                      <span className="text-gray-500">Kích thước mặt</span>
                      <span className="font-medium text-primary text-right">{product.dialSize}</span>
                    </li>
                    <li className="flex justify-between">
                      <span className="text-gray-500">Chất liệu kính</span>
                      <span className="font-medium text-primary text-right">{product.glassMaterial?.name}</span>
                    </li>
                    <li className="flex justify-between">
                      <span className="text-gray-500">Chống nước</span>
                      <span className="font-medium text-primary text-right">{product.waterResistance}</span>
                    </li>
                    <li className="flex justify-between">
                      <span className="text-gray-500">Phong cách</span>
                      <span className="font-medium text-primary text-right">{product.style?.name}</span>
                    </li>
                  </>
                )}
              </ul>
            </div>
          </div>
        </div>

        {/* Reviews / Comments Section */}
        <div className="mt-8">
          <Comments productId={product.id} variants={product.variants} />
        </div>

      </div>
    </div>
  );
};

export default ProductDetailPage;
