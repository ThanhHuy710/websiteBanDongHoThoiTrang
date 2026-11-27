import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { ShoppingCart, Heart, Trash2, ArrowRight, LogIn, Loader2, Minus, Plus } from 'lucide-react';
import useCartStore from '../../store/useCartStore';
import { useAuth } from '../../contexts/AuthContext';
import Button from '../../components/ui/Button';

export default function CartPage() {
  const { user } = useAuth();
  const navigate = useNavigate();
  const {
    items, totalQuantity, totalPrice, isLoading, fetchCart, updateQuantity, removeItem,
    appliedDiscount, applyDiscount
  } = useCartStore();
  const [voucherInput, setVoucherInput] = useState('');
  const [showLoginPrompt, setShowLoginPrompt] = useState(false);

  useEffect(() => {
    if (user && user.id) {
      fetchCart(user.id);
    } else {
      // Hiển thị giỏ hàng từ LocalStorage cho khách
      fetchCart(null);
    }
  }, [user, fetchCart]);

  const formatPrice = (price) => {
    return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(price);
  };

  const calculateDiscountAmount = () => {
    if (!appliedDiscount) return 0;

    if (appliedDiscount.type?.code?.includes('PERCENTAGE')) {
      let amount = (totalPrice * appliedDiscount.discountValue) / 100;
      if (appliedDiscount.maxDiscountAmount && amount > appliedDiscount.maxDiscountAmount) {
        return appliedDiscount.maxDiscountAmount;
      }
      return amount;
    } else {
      return appliedDiscount.discountValue;
    }
  };

  const discountAmount = calculateDiscountAmount();

  const handleIncrement = (item) => {
    updateQuantity(user?.id || null, item.id, item.quantity + 1);
  };

  const handleDecrement = (item) => {
    if (item.quantity > 1) {
      updateQuantity(user?.id || null, item.id, item.quantity - 1);
    }
  };

  // Khi khách bấm "Thanh toán" mà chưa đăng nhập → hiện thông báo
  const handleCheckout = () => {
    if (!user) {
      setShowLoginPrompt(true);
      return;
    }
    navigate('/checkout');
  };

  // Hiển thị loading spinner trong khi fetch
  if (isLoading && items.length === 0) {
    return (
      <div className="min-h-[60vh] flex flex-col items-center justify-center bg-slate-50">
        <Loader2 className="w-10 h-10 text-primary animate-spin mb-4" />
        <p className="text-gray-500 font-sans">Đang tải giỏ hàng...</p>
      </div>
    );
  }

  if (!isLoading && items.length === 0) {
    return (
      <div className="min-h-[60vh] flex flex-col items-center justify-center bg-slate-50">
        <ShoppingCart className="w-16 h-16 text-gray-300 mb-4" />
        <h2 className="text-2xl  text-primary mb-2">Giỏ hàng trống</h2>
        <p className="text-gray-500 mb-6 font-sans">Chưa có sản phẩm nào trong giỏ hàng của bạn.</p>
        <Link to="/">
          <Button variant="primary">Tiếp tục mua sắm</Button>
        </Link>
      </div>
    );
  }

  return (
    <section className="bg-slate-50 py-8 md:py-16 min-h-screen">
      <div className="mx-auto max-w-7xl px-4 2xl:px-0">
        <h2 className="text-3xl  font-bold text-primary mb-8">Giỏ Hàng Của Bạn</h2>

        {/* Banner thông báo cho khách chưa đăng nhập */}
        {!user && (
          <div className="mb-6 flex items-center gap-3 bg-amber-50 border border-amber-200 text-amber-800 rounded-luxury px-5 py-4 font-sans text-sm">
            <LogIn className="w-5 h-5 shrink-0 text-amber-600" />
            <span>
              Bạn đang mua hàng với tư cách <strong>khách</strong>. Giỏ hàng được lưu trên thiết bị này.{' '}
              <Link to="/login" className="underline font-semibold hover:text-amber-900">
                Đăng nhập
              </Link>{' '}
              để lưu giỏ hàng vĩnh viễn.
            </span>
          </div>
        )}

        <div className="mt-6 sm:mt-8 md:gap-6 lg:flex lg:items-start xl:gap-8">

          {/* Cột trái: Danh sách sản phẩm */}
          <div className="mx-auto w-full flex-none lg:max-w-2xl xl:max-w-4xl">
            <div className="space-y-6">

              {items.map((item) => (
                <div key={item.id} className="rounded-luxury border border-gray-100 bg-white p-4 shadow-card hover:shadow-card-hover transition-shadow duration-300 md:p-6">
                  <div className="space-y-4 md:flex md:items-center md:justify-between md:gap-6 md:space-y-0">

                    {/* Hình ảnh */}
                    <Link to={`/product/${item.productId}`} className="shrink-0 md:order-1 w-24 h-24 bg-gray-50 rounded-luxury flex items-center justify-center overflow-hidden">
                      <img
                        className="w-full h-full object-cover object-center"
                        src={item.imageUrl || "/watch.png"}
                        alt={item.productName}
                        onError={(e) => { e.target.src = '/watch.png'; e.target.onerror = null; }}
                      />
                    </Link>

                    {/* Bộ đếm số lượng & Giá tiền */}
                    <div className="flex items-center justify-between md:order-3 md:justify-end w-full md:w-auto">
                      <div className="flex items-center border border-gray-200 rounded-luxury overflow-hidden">
                        <button
                          onClick={() => handleDecrement(item)}
                          disabled={isLoading}
                          className="inline-flex h-8 w-8 shrink-0 items-center justify-center bg-gray-50 hover:bg-gray-100 focus:outline-none focus:ring-2 focus:ring-gray-100 disabled:opacity-50"
                        >
                          <Minus className="h-3 w-3 text-primary" aria-hidden="true" />
                        </button>
                        <input
                          type="text"
                          readOnly
                          className="w-10 shrink-0 border-0 bg-white text-center text-sm font-medium text-primary focus:outline-none focus:ring-0"
                          value={item.quantity}
                        />
                        <button
                          onClick={() => handleIncrement(item)}
                          disabled={isLoading}
                          className="inline-flex h-8 w-8 shrink-0 items-center justify-center bg-gray-50 hover:bg-gray-100 focus:outline-none focus:ring-2 focus:ring-gray-100 disabled:opacity-50"
                        >
                          <Plus className="h-3 w-3 text-primary" aria-hidden="true" />
                        </button>
                      </div>
                      <div className="text-end md:order-4 md:w-32 ml-4">
                        <p className="text-lg font-bold font-sans text-danger">{formatPrice(item.price)}</p>
                      </div>
                    </div>

                    {/* Thông tin sản phẩm */}
                    <div className="w-full min-w-0 flex-1 space-y-4 md:order-2 md:max-w-md">
                      <Link to={`/product/${item.productId}`} className="text-base  font-semibold text-primary hover:text-gold transition-colors line-clamp-2">
                        {item.productName}
                      </Link>

                      <div className="text-sm font-sans text-gray-500 flex flex-col gap-1">
                        <span>SKU: <span className="font-medium text-gray-700">{item.sku}</span></span>
                        <span>Phiên bản: <span className="font-medium text-gray-700">{item.colorScheme}</span></span>
                      </div>

                      <div className="flex items-center gap-4">
                        <button type="button" className="inline-flex items-center text-sm font-medium text-gray-500 hover:text-gold transition-colors">
                          <Heart className="w-4 h-4 mr-1.5" />
                          Yêu thích
                        </button>

                        <button
                          onClick={() => removeItem(user?.id || null, item.id)}
                          disabled={isLoading}
                          className="inline-flex items-center text-sm font-medium text-danger hover:text-red-700 transition-colors disabled:opacity-50"
                        >
                          <Trash2 className="w-4 h-4 mr-1.5" />
                          Xóa
                        </button>
                      </div>
                    </div>
                  </div>
                </div>
              ))}

            </div>
          </div>

          {/* Cột phải: Summary */}
          <div className="mx-auto mt-6 max-w-4xl flex-1 space-y-6 lg:mt-0 lg:w-full">
            <div className="space-y-4 rounded-luxury border border-gray-100 bg-white p-4 shadow-card sm:p-6">
              <p className="text-xl  font-semibold text-primary border-b border-gray-100 pb-4">Tổng quan đơn hàng</p>

              <div className="space-y-4 font-sans">
                <div className="space-y-3">
                  <dl className="flex items-center justify-between gap-4">
                    <dt className="text-base font-normal text-gray-500">Tạm tính ({totalQuantity} sản phẩm)</dt>
                    <dd className="text-base font-medium text-primary">{formatPrice(totalPrice)}</dd>
                  </dl>

                  <dl className="flex items-center justify-between gap-4">
                    <dt className="text-base font-normal text-gray-500">Giảm giá</dt>
                    <dd className="text-base font-medium text-green-600">
                      {discountAmount > 0 ? `- ${formatPrice(discountAmount)}` : '0 ₫'}
                    </dd>
                  </dl>

                  <dl className="flex items-center justify-between gap-4">
                    <dt className="text-base font-normal text-gray-500">Phí vận chuyển</dt>
                    <dd className="text-base font-medium text-primary">Miễn phí</dd>
                  </dl>
                </div>

                <dl className="flex items-center justify-between gap-4 border-t border-gray-100 pt-4">
                  <dt className="text-lg font-bold text-primary">Tổng cộng</dt>
                  <dd className="text-xl font-bold text-danger">
                    {formatPrice(totalPrice - discountAmount)}
                  </dd>
                </dl>
              </div>

              {/* Nút thanh toán — chặn nếu chưa đăng nhập */}
              <button
                onClick={handleCheckout}
                className="w-full mt-4 flex items-center justify-center gap-2 bg-danger hover:bg-red-700 text-white font-semibold rounded-luxury h-12 text-base transition-colors"
              >
                Tiến Hành Thanh Toán
                <ArrowRight className="w-5 h-5" />
              </button>

              {/* Modal yêu cầu đăng nhập khi nhấn thanh toán */}
              {showLoginPrompt && (
                <div className="mt-4 rounded-luxury border border-amber-200 bg-amber-50 p-4 text-sm font-sans text-amber-800 space-y-3">
                  <p className="font-semibold">Bạn cần đăng nhập để thanh toán</p>
                  <p className="text-amber-700">Giỏ hàng của bạn sẽ được giữ nguyên sau khi đăng nhập.</p>
                  <div className="flex gap-2 pt-1">
                    <Link to="/login" className="flex-1">
                      <button className="w-full py-2 rounded-luxury bg-primary text-white font-semibold hover:opacity-90 transition text-sm">
                        Đăng nhập
                      </button>
                    </Link>
                    <Link to="/register" className="flex-1">
                      <button className="w-full py-2 rounded-luxury border border-primary text-primary font-semibold hover:bg-primary/5 transition text-sm">
                        Tạo tài khoản
                      </button>
                    </Link>
                  </div>
                  <button
                    onClick={() => setShowLoginPrompt(false)}
                    className="w-full text-center text-xs text-gray-500 hover:text-gray-700 mt-1"
                  >
                    Đóng
                  </button>
                </div>
              )}

              <div className="flex items-center justify-center gap-2 mt-4">
                <span className="text-sm font-normal text-gray-500 font-sans">hoặc</span>
                <Link to="/" className="inline-flex items-center gap-2 text-sm font-medium text-gold hover:underline transition-all">
                  Tiếp tục mua sắm
                  <ArrowRight className="w-4 h-4" />
                </Link>
              </div>
            </div>

            <div className="space-y-4 rounded-luxury border border-gray-100 bg-white p-4 shadow-card sm:p-6">
              <form className="space-y-4" onSubmit={(e) => { e.preventDefault(); applyDiscount(voucherInput); }}>
                <div>
                  <label htmlFor="voucher" className="mb-2 block text-sm font-medium text-primary font-sans"> Mã giảm giá / Quà tặng </label>
                  <div className="flex gap-2">
                    <input
                      type="text"
                      id="voucher"
                      className="block w-full rounded-luxury border border-gray-300 bg-gray-50 p-2.5 text-sm text-primary focus:border-gold focus:ring-gold font-sans outline-none"
                      placeholder="Nhập mã..."
                      value={voucherInput}
                      onChange={(e) => setVoucherInput(e.target.value)}
                    />
                    <Button type="submit" variant="outline" className="whitespace-nowrap" isLoading={isLoading}>Áp dụng</Button>
                  </div>
                  {appliedDiscount && (
                    <p className="mt-2 text-sm text-green-600 font-medium">Đang áp dụng mã: {appliedDiscount.code}</p>
                  )}
                </div>
              </form>
            </div>
          </div>

        </div>
      </div>
    </section>
  );
}
