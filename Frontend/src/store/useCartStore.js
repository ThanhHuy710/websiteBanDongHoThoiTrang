import { create } from 'zustand';
import CartService from '../services/CartService';
import toast from 'react-hot-toast';

// ==================== LocalStorage Helpers ====================
const GUEST_CART_KEY = 'guest_cart';
//đọc giỏ hàng guest từ browser.
const loadGuestCart = () => {
  try {
    const raw = localStorage.getItem(GUEST_CART_KEY);
    return raw ? JSON.parse(raw) : [];
  } catch {
    return [];
  }
};
//lưu giỏ hàng guest vào browser.
const saveGuestCart = (items) => {
  localStorage.setItem(GUEST_CART_KEY, JSON.stringify(items));
};
//xóa giỏ hàng guest khỏi browser.
const clearGuestCart = () => {
  localStorage.removeItem(GUEST_CART_KEY);
};

const toCartItem = (detail) => {
  const variant = detail?.variant || {};
  return {
    id: detail?.id,
    variantId: variant.id,
    quantity: detail?.quantity || 0,
    price: Number(variant.listedPrice || 0),
    productId: variant.product?.id || '',
    productName: variant.product?.name || '',
    imageUrl: variant.imageUrl || '',
    sku: variant.sku || '',
    colorScheme: variant.colorScheme || '',
  };
};
//chuyển tất cả cart detail thành format Frontend
const getServerCartItems = (cartData) =>
  (cartData?.details || []).map(toCartItem);

// Tính tổng từ mảng items
const calcTotals = (items) => ({
  totalQuantity: items.reduce((acc, i) => acc + i.quantity, 0),
  totalPrice: items.reduce((acc, i) => acc + i.price * i.quantity, 0),
});

/**
 * Gộp các item cùng variantId thành 1 dòng (cộng quantity).
 * Giữ lại row đầu tiên, lấy id của row đầu tiên để xóa/update sau này.
 */
const deduplicateByVariant = (items) => {
  const map = new Map();
  for (const item of items) {
    const key = item.variantId;
    if (map.has(key)) {
      const existing = map.get(key);
      map.set(key, { ...existing, quantity: existing.quantity + item.quantity });
    } else {
      map.set(key, { ...item });
    }
  }
  return Array.from(map.values());
};

// ==================== Store ====================
// Store quản lý giỏ hàng khách và người dùng đăng nhập: tải, đồng bộ và cập nhật sản phẩm.
const useCartStore = create((set, get) => ({
  items: [],
  totalQuantity: 0,
  totalPrice: 0,
  isLoading: false,

  // ---- Init guest cart từ localStorage khi app khởi động (chưa đăng nhập) ----
  initGuestCart: () => {
    const items = loadGuestCart();
    set({ items, ...calcTotals(items) });
  },

  // ---- Lấy giỏ hàng từ API (đã đăng nhập) ----
  fetchCart: async (userId) => {
    if (!userId) {
      // Không đăng nhập → load từ localStorage
      const items = loadGuestCart();
      set({ items, ...calcTotals(items) });
      return;
    }

    set({ isLoading: true });
    try {
      const response = await CartService.getCart(userId);
      const cartData = response.data?.data || response.data;
      if (cartData?.details) {
        // Gộp các item cùng variantId (trường hợp server lưu trùng)
        const items = deduplicateByVariant(getServerCartItems(cartData));
        set({
          items,
          totalQuantity:
            cartData.totalQuantity ||
            items.reduce((acc, item) => acc + item.quantity, 0),
          totalPrice:
            cartData.totalPrice ||
            items.reduce(
              (acc, item) => acc + item.price * item.quantity,
              0
            ),
        });
      }
    } catch (error) {
      console.error('Lỗi khi lấy giỏ hàng:', error);
    } finally {
      set({ isLoading: false });
    }
  },

  // ---- Thêm vào giỏ ----
  addToCart: async (userId, variantId, quantity = 1, productInfo = null) => {
    // --- Chưa đăng nhập: lưu vào localStorage ---
    if (!userId) {
      const items = loadGuestCart();
      const existIndex = items.findIndex((i) => i.variantId === variantId);
      if (existIndex >= 0) {
        items[existIndex].quantity += quantity;
      } else {
        // productInfo có thể có { variantId, productName, price, imageUrl, sku, colorScheme, productId }
        items.push({
          id: `guest-${variantId}`,
          variantId,
          quantity,
          price: productInfo?.price || 0,
          productName: productInfo?.productName || '',
          imageUrl: productInfo?.imageUrl || '',
          sku: productInfo?.sku || '',
          colorScheme: productInfo?.colorScheme || '',
          productId: productInfo?.productId || '',
        });
      }
      saveGuestCart(items);
      set({ items, ...calcTotals(items) });
      toast.success('Sản phẩm đã được thêm vào giỏ hàng!');
      return;
    }

    // --- Đã đăng nhập: gọi API ---
    set({ isLoading: true });
    try {
      const request = { variantId, quantity };
      const response = await CartService.addItem(userId, request);
      const cartData = response.data?.data || response.data;

      if (cartData?.details) {
        const items = getServerCartItems(cartData);
        set({
          items,
          totalQuantity:
            cartData.totalQuantity ||
            items.reduce((acc, item) => acc + item.quantity, 0),
          totalPrice:
            cartData.totalPrice ||
            items.reduce(
              (acc, item) => acc + item.price * item.quantity,
              0
            ),
        });
        toast.success('Sản phẩm đã được thêm vào giỏ hàng!');
      }
    } catch (error) {
      console.error('Lỗi khi thêm vào giỏ hàng:', error);
      toast.error('Có lỗi xảy ra khi thêm vào giỏ hàng.');
    } finally {
      set({ isLoading: false });
    }
  },

  // ---- Cập nhật số lượng (guest: local / logged: API) ----
  updateQuantity: async (userId, itemId, quantity) => {
    // Nếu là item guest (id bắt đầu bằng 'guest-') → xử lý local dù có userId
    const isGuestItem = typeof itemId === 'string' && itemId.startsWith('guest-');

    if (!userId || isGuestItem) {
      const items = loadGuestCart().map((i) =>
        i.id === itemId ? { ...i, quantity } : i
      );
      const filtered = items.filter((i) => i.quantity > 0);
      saveGuestCart(filtered);
      set({ items: filtered, ...calcTotals(filtered) });
      return;
    }

    if (quantity <= 0) {
      return get().removeItem(userId, itemId);
    }

    set({ isLoading: true });
    try {
      const request = { quantity };
      const response = await CartService.updateItem(userId, itemId, request);
      const cartData = response.data?.data || response.data;

      if (cartData?.details) {
        const items = getServerCartItems(cartData);
        set({
          items,
          totalQuantity:
            cartData.totalQuantity ||
            items.reduce((acc, item) => acc + item.quantity, 0),
          totalPrice:
            cartData.totalPrice ||  
            items.reduce(
              (acc, item) => acc + item.price * item.quantity,
              0
            ),
        });
      }
    } catch (error) {
      console.error('Lỗi cập nhật số lượng:', error);
      toast.error('Có lỗi xảy ra khi cập nhật số lượng.');
      get().fetchCart(userId);
    } finally {
      set({ isLoading: false });
    }
  },

  // ---- Xóa sản phẩm ----
  removeItem: async (userId, itemId) => {
    // Nếu là item guest (id bắt đầu bằng 'guest-') → chỉ xóa local, không gọi API
    const isGuestItem = typeof itemId === 'string' && itemId.startsWith('guest-');

    if (!userId || isGuestItem) {
      const items = loadGuestCart().filter((i) => i.id !== itemId);
      saveGuestCart(items);
      // Cũng cập nhật store state (xóa khỏi danh sách hiện tại)
      const storeItems = get().items.filter((i) => i.id !== itemId);
      set({ items: storeItems, ...calcTotals(storeItems) });
      toast.success('Đã xóa sản phẩm khỏi giỏ hàng.');
      return;
    }

    // Đã đăng nhập và item thuộc server → gọi API
    const previousItems = get().items;
    set((state) => ({
      items: state.items.filter((item) => item.id !== itemId),
    }));

    try {
      await CartService.removeItem(userId, itemId);
      toast.success('Đã xóa sản phẩm khỏi giỏ hàng.');
      get().fetchCart(userId);
    } catch (error) {
      console.error('Lỗi khi xóa sản phẩm:', error);
      toast.error('Có lỗi xảy ra khi xóa sản phẩm.');
      set({ items: previousItems });
    }
  },

  // ---- Đồng bộ giỏ hàng guest lên server sau khi đăng nhập/đăng ký ----
  syncGuestCartToServer: async (userId) => {
    const guestItems = loadGuestCart();
    if (!guestItems || guestItems.length === 0) {
      // Không có gì để sync, chỉ fetch cart từ server
      await get().fetchCart(userId);
      return;
    }

    const payload = guestItems.map((i) => ({
      variantId: i.variantId,
      quantity: i.quantity,
    }));

    try {
      const response = await CartService.syncCart(userId, payload);
      // Chỉ xóa localStorage sau khi server xác nhận đồng bộ thành công.
      clearGuestCart();
      const cartData = response.data?.data || response.data;
      if (cartData?.details) {
        // Gộp các item cùng variantId (trường hợp server lưu trùng)
        const items = deduplicateByVariant(getServerCartItems(cartData));
        set({
          items,
          ...calcTotals(items),
        });
      }
    } catch (error) {
      console.error('Lỗi khi đồng bộ giỏ hàng:', error);
      // Dù lỗi sync vẫn lấy cart từ server
      await get().fetchCart(userId);
    }
  },

  // ---- Xóa toàn bộ giỏ (Frontend state only) ----
  clearCart: () => {
    clearGuestCart();
    set({ items: [], totalQuantity: 0, totalPrice: 0, appliedDiscount: null });
  },

  // ==================== Mã giảm giá ====================
  appliedDiscount: null,

  applyDiscount: async (code) => {
    // VALIDATE FORM: Kiểm tra mã giảm giá trước khi yêu cầu áp dụng.
    if (!code || code.trim() === '') {
      set({ appliedDiscount: null });
      return;
    }

    set({ isLoading: true });
    try {
      const { default: DiscountService } = await import(
        '../services/DiscountService'
      );
      const response = await DiscountService.checkDiscountCode(code);
      const discountData = response.data?.data || response.data;
      if (discountData && discountData.code) {
        const currentTotal = get().totalPrice;
        if (
          discountData.type?.code?.includes('MIN_ORDER') &&
          currentTotal < (discountData.minOrderValue || 0)
        ) {
          toast.error(
            `Mã giảm giá yêu cầu đơn hàng tối thiểu ${new Intl.NumberFormat(
              'vi-VN',
              { style: 'currency', currency: 'VND' }
            ).format(discountData.minOrderValue)}`
          );
          set({ appliedDiscount: null });
          return;
        }

        set({ appliedDiscount: discountData });
        const isPercent = discountData.type?.code?.includes('PERCENTAGE');
        toast.success(
          `Áp dụng mã ${discountData.code} thành công! (Giảm ${
            isPercent
              ? discountData.discountValue + '%'
              : new Intl.NumberFormat('vi-VN', {
                  style: 'currency',
                  currency: 'VND',
                }).format(discountData.discountValue)
          })`
        );
      }
    } catch (error) {
      console.error('Lỗi áp dụng mã giảm giá:', error);
      toast.error(
        error.response?.data?.message ||
          'Mã giảm giá không hợp lệ hoặc đã hết hạn.'
      );
      set({ appliedDiscount: null });
    } finally {
      set({ isLoading: false });
    }
  },
}));

export default useCartStore;
