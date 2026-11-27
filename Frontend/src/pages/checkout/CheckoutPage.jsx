import { useState,useEffect } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { ShoppingCart, Check, CreditCard, Banknote, Crown, Truck } from 'lucide-react';
import useCartStore from '../../store/useCartStore';
import { useAuth } from '../../contexts/AuthContext';
import Button from '../../components/ui/Button';
import OrderService from '../../services/OrderService';
import ShippingService from '../../services/ShippingService';
import LocationService from '../../services/LocationService';
import OpenStreetMapService from '../../services/OpenStreetMapService';
import PaymentService from '../../services/PaymentService';
import toast from 'react-hot-toast';
//trang thanh toán
export default function CheckoutPage() {
  const navigate = useNavigate();
  const { user } = useAuth();
  const { items, totalPrice, clearCart, appliedDiscount } = useCartStore();
  
  //tính tiền giảm giá
  const calculateDiscountAmount = () => {
    if (!appliedDiscount) return 0;
    //nếu giảm giá theo phần trăm
    if (appliedDiscount.type?.code?.includes('PERCENTAGE')) {
      let amount = (totalPrice * appliedDiscount.discountValue) / 100;
      //max vs min
      if (appliedDiscount.maxDiscountAmount && amount > appliedDiscount.maxDiscountAmount) {
        return appliedDiscount.maxDiscountAmount;
      }
      return amount;
    } else {
      return appliedDiscount.discountValue;
    }
  };

  const [shippingFee, setShippingFee] = useState(0);
  const [assignedBranchId, setAssignedBranchId] = useState(null);
  const discountAmount = calculateDiscountAmount();
  const rankDiscountPercent = Number(user?.rank?.discountPercent || 0);
  //tính giảm giá vip
  const vipDiscountAmount = Math.min(totalPrice, (totalPrice * rankDiscountPercent) / 100);
  const totalDiscountAmount = Math.min(totalPrice, discountAmount + vipDiscountAmount);
  const effectiveShippingFee = user?.rank?.isFreeShipping ? 0 : shippingFee;
  const finalTotal = Math.max(0, totalPrice - totalDiscountAmount + effectiveShippingFee);
  const [address, setAddress] = useState("");
  const [paymentMethod, setPaymentMethod] = useState("pay-uuid-cod");
  const [isSubmitting, setIsSubmitting] = useState(false);

  // States cho địa chỉ
  const [provinces, setProvinces] = useState([]);
  const [districts, setDistricts] = useState([]);
  const [wards, setWards] = useState([]);
  const [selectedProvince, setSelectedProvince] = useState("");
  const [selectedDistrict, setSelectedDistrict] = useState("");
  const [selectedWard, setSelectedWard] = useState("");

  // Khởi tạo data từ user
  useEffect(() => {
    if (user && user.toProvinceId) {
      //lấy địa chỉ từ user nếu đã set 
      // eslint-disable-next-line react-hooks/set-state-in-effect
      setSelectedProvince(user.toProvinceId);
      setAddress(user.detailedAddress || "");
    }
  }, [user]);

  // Fetch tỉnh/thành
  useEffect(() => {
    LocationService.getProvinces()
      .then(res => {
        if (res.data) setProvinces(res.data);
      })
      .catch(err => console.error("Error fetching provinces:", err));
  }, []);

  // Fetch quận/huyện khi tỉnh đổi
  useEffect(() => {
    //kiểm tra nếu ng dùng đã có tỉnh thì bỏ qua
    if (selectedProvince) {
      LocationService.getDistricts(selectedProvince)
        .then(res => {
          setDistricts(res.data || []);
          if (user && String(user.toProvinceId) === String(selectedProvince) && user.toDistrictId) {
            setSelectedDistrict(user.toDistrictId);
          } else {
            setSelectedDistrict("");
            setWards([]);
            setSelectedWard("");
          }
          setShippingFee(0);
          setAssignedBranchId(null);
        })
        .catch(err => console.error("Error fetching districts:", err));
    } else {
      // eslint-disable-next-line react-hooks/set-state-in-effect
      setDistricts([]);
      setWards([]);
      setSelectedDistrict("");
      setSelectedWard("");
    }
  }, [selectedProvince, user]);

  // Fetch phường/xã khi quận đổi
  useEffect(() => {
    if (selectedDistrict) {
      LocationService.getWards(selectedDistrict)
        .then(res => {
          setWards(res.data || []);
          if (user && String(user.toDistrictId) === String(selectedDistrict) && user.toWardCode) {
            setSelectedWard(user.toWardCode);
          } else {
            setSelectedWard("");
          }
          setShippingFee(0); // Reset fee
          setAssignedBranchId(null);
        })
        .catch(err => console.error("Error fetching wards:", err));
    } else {
      // eslint-disable-next-line react-hooks/set-state-in-effect
      setWards([]);
      setSelectedWard("");
      setShippingFee(0);
      setAssignedBranchId(null);
    }
  }, [selectedDistrict, user]);

  // tính phí shipping khi địa chỉ thay đổi
  useEffect(() => {
    const fetchShippingFee = async () => {
      if (selectedProvince && selectedDistrict && selectedWard && address.trim()) {
        try {
          const provinceName = provinces.find(p => String(p.ProvinceID) === String(selectedProvince))?.ProvinceName || "";
          const districtName = districts.find(d => String(d.DistrictID) === String(selectedDistrict))?.DistrictName || "";
          const wardName = wards.find(w => String(w.WardCode) === String(selectedWard))?.WardName || "";
          let latitude = 0;
          let longitude = 0;

          // gọi openstreetmap để tìm lat long
          //tạo mảng để query
          const addressQueries = [
            `${address}, ${wardName}, ${districtName}, ${provinceName}`,
            `${wardName}, ${districtName}, ${provinceName}`,
            `${districtName}, ${provinceName}`
          ];

          let osmData = null;
          //gọi mảng
          for (const query of addressQueries) {
            osmData = await OpenStreetMapService.getCoordinates(query);
            if (osmData && osmData.length > 0) {
              break;
            }
          }

          if (osmData && osmData.length > 0) {
            latitude = parseFloat(osmData[0].lat);
            longitude = parseFloat(osmData[0].lon);
          }

          // tính tổng
          const insuranceValue = items.reduce(
            (acc, curr) => acc + curr.price * curr.quantity,
            0,
          );

          // gọi API tính phí vận chuyển
          const res = await ShippingService.calculateFee({
            customerLat: latitude,
            customerLng: longitude,
            toDistrictId: parseInt(selectedDistrict), // GHN ID
            toWardCode: selectedWard.toString(),
            serviceTypeId: 2,
            insuranceValue: insuranceValue,
            height: 10, length: 15, width: 15, weight: 500
          });

          if (res && res.success) {
            setShippingFee(res.data?.totalFee || 0);
            setAssignedBranchId(res.data?.branchId || null);
          }
        } catch (err) {
          console.error("Lỗi tính phí:", err);
          setShippingFee(0);
          setAssignedBranchId(null);
        }
      } else {
        setShippingFee(0);
      }
    };

    // thêm delay 1s để tránh gọi API quá nhiều lần khi người dùng nhập địa chỉ
    const delay = setTimeout(() => {
      fetchShippingFee();
    }, 1000);

    return () => clearTimeout(delay);
  }, [selectedProvince, selectedDistrict, selectedWard, address, items, provinces, districts, wards]);

  const formatPrice = (price) => {
    return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(price);
  };

  // VALIDATE FORM: Kiểm tra địa chỉ, giỏ hàng và phiên đăng nhập trước khi đặt hàng.
  const handleCheckout = async (e) => {
    e.preventDefault();

    if (!selectedProvince || !selectedDistrict || !selectedWard || !address.trim()) {
      toast.error("Vui lòng nhập đầy đủ thông tin địa chỉ giao hàng.");
      return;
    }

    if (items.length === 0) {
      toast.error("Giỏ hàng của bạn đang trống.");
      return;
    }

    if (!user || !user.id) {
      toast.error("Vui lòng đăng nhập lại.");
      navigate("/login");
      return;
    }

    if (!assignedBranchId) {
      toast.error("Chưa xác định được chi nhánh giao hàng. Vui lòng chờ hệ thống tính lại phí vận chuyển.");
      return;
    }

    setIsSubmitting(true);

    try {
      // Map cart items sang order details
      const details = items.map(item => ({
        variantId: item.variantId,
        quantity: item.quantity
      }));

      const provinceName = provinces.find(p => String(p.ProvinceID) === String(selectedProvince))?.ProvinceName || "";
      const districtName = districts.find(d => String(d.DistrictID) === String(selectedDistrict))?.DistrictName || "";
      const wardName = wards.find(w => String(w.WardCode) === String(selectedWard))?.WardName || "";
      const fullAddress = `${address}, ${wardName}, ${districtName}, ${provinceName}`;

      let latitude = 0;
      let longitude = 0;

      try {
        // Fallback array for OSM search
        const addressQueries = [
          `${address}, ${wardName}, ${districtName}, ${provinceName}`, // Query 1: full address
          `${wardName}, ${districtName}, ${provinceName}`,             // Query 2: ward + district + province
          `${districtName}, ${provinceName}`                           // Query 3: district + province
        ];

        let osmData = null;
        for (const query of addressQueries) {
          osmData = await OpenStreetMapService.getCoordinates(query);
          if (osmData && osmData.length > 0) {
            break; // Tìm thấy toạ độ
          }
        }

        if (!osmData || osmData.length === 0) {
          toast.error("Không thể xác định vị trí từ địa chỉ đã nhập. Vui lòng kiểm tra lại địa chỉ hoặc chọn địa chỉ chính xác hơn.");
          setIsSubmitting(false);
          return;
        }
        latitude = parseFloat(osmData[0].lat);
        longitude = parseFloat(osmData[0].lon);
      } catch {
        toast.error("Không thể kết nối đến dịch vụ bản đồ. Vui lòng thử lại sau.");
        setIsSubmitting(false);
        return;
      }

      const requestPayload = {
        userId: user.id,
        paymentMethodId: paymentMethod,
        shippingAddress: fullAddress,
        provinceCode: selectedProvince.toString(),
        districtCode: selectedDistrict.toString(),
        wardCode: selectedWard.toString(),
        branchId: assignedBranchId,
        shippingFee: effectiveShippingFee,
        latitude: latitude,
        longitude: longitude,
        discountCode: appliedDiscount ? appliedDiscount.code : null,
        details: details
      };

      const response = await OrderService.create(requestPayload);
      clearCart();
      const orderId = response.data?.data?.id || response.data?.id;

      if (paymentMethod === 'pay-uuid-vnpay' && orderId) {
        toast.loading("Đang tạo URL thanh toán VNPAY...", { id: "payment" });
        try {
          const res = await PaymentService.createPaymentUrl(orderId, finalTotal);
          if (res.success) {
            toast.dismiss("payment");
            window.location.href = res.data;
            return;
          } else {
            toast.error("Không thể tạo URL thanh toán. Vui lòng thanh toán lại trong đơn hàng.", { id: "payment" });
          }
        } catch {
          toast.error("Đã xảy ra lỗi khi kết nối VNPAY.", { id: "payment" });
        }
      }

      toast.success("Đặt hàng thành công!");
      if (orderId) {
        navigate(`/order/${orderId}`);
      } else {
        navigate("/");
      }
    } catch (error) {
      console.error("Lỗi khi đặt hàng:", error);
      toast.error(error.response?.data?.message || "Có lỗi xảy ra khi đặt hàng.");
    } finally {
      setIsSubmitting(false);
    }
  };

  // Nếu không có sản phẩm trong giỏ, không cho phép thanh toán
  if (items.length === 0) {
    return (
      <div className="min-h-[60vh] flex flex-col items-center justify-center bg-slate-50">
        <ShoppingCart className="w-16 h-16 text-gray-300 mb-4" />
        <h2 className="text-2xl  text-primary mb-2">Không có sản phẩm để thanh toán</h2>
        <Link to="/">
          <Button variant="primary">Trở về Trang chủ</Button>
        </Link>
      </div>
    );
  }

  return (
    <section className="bg-slate-50 py-8 antialiased md:py-16 min-h-screen">
      <div className="mx-auto max-w-7xl px-4 2xl:px-0">
        {user?.rank && (
          <div className="mb-6 flex items-start gap-4 rounded-2xl border border-amber-200 bg-gradient-to-r from-amber-50 to-yellow-50 p-5 text-amber-950 shadow-sm">
            <Crown className="mt-0.5 shrink-0 text-gold" size={26} />
            <div>
              <p className="font-bold">Ưu đãi thành viên hạng {user.rank.name}</p>
              <p className="mt-1 text-sm">
                Chúc mừng, đơn hàng này được tự động giảm {rankDiscountPercent.toLocaleString('vi-VN')}%
                {user.rank.isFreeShipping ? ' và miễn phí vận chuyển!' : '.'}
              </p>
            </div>
          </div>
        )}

        {/* Breadcrumb Steps */}
        <ol className="items-center flex w-full max-w-2xl text-center text-sm font-medium text-gray-500 sm:text-base mb-8">
          <li className="flex items-center text-primary after:mx-6 after:hidden after:h-1 after:w-full after:border-b after:border-gray-200 sm:after:inline-block sm:after:content-[''] md:w-full xl:after:mx-10">
            <span className="flex items-center after:mx-2 after:text-gray-200 after:content-['/'] sm:after:hidden">
              <Check className="me-2 h-4 w-4 sm:h-5 sm:w-5" />
              Giỏ hàng
            </span>
          </li>
          <li className="flex items-center text-primary after:mx-6 after:hidden after:h-1 after:w-full after:border-b after:border-gray-200 sm:after:inline-block sm:after:content-[''] md:w-full xl:after:mx-10">
            <span className="flex items-center after:mx-2 after:text-gray-200 after:content-['/'] sm:after:hidden">
              <Check className="me-2 h-4 w-4 sm:h-5 sm:w-5" />
              Thanh toán
            </span>
          </li>
          <li className="flex shrink-0 items-center text-gray-500">
            <ShoppingCart className="me-2 h-4 w-4 sm:h-5 sm:w-5" />
            Hoàn tất
          </li>
        </ol>

        <form onSubmit={handleCheckout} className="mt-6 sm:mt-8 lg:flex lg:items-start lg:gap-12 xl:gap-16">

          <div className="min-w-0 flex-1 space-y-8">

            {/* Delivery Details */}
            <div className="space-y-4 rounded-luxury border border-gray-100 bg-white p-6 shadow-card">
              <h2 className="text-xl  font-semibold text-primary">Thông tin giao hàng</h2>

              <div className="grid grid-cols-1 gap-4 md:grid-cols-3">
                {/* Tỉnh/Thành phố */}
                <div>
                  <label htmlFor="province" className="mb-2 block text-sm font-medium text-gray-900 font-sans"> Tỉnh/Thành phố * </label>
                  <select
                    id="province"
                    className="block w-full rounded-luxury border border-gray-300 bg-gray-50 p-2.5 text-sm text-gray-900 focus:border-gold focus:ring-gold outline-none"
                    value={selectedProvince}
                    onChange={(e) => setSelectedProvince(e.target.value)}
                    required
                  >
                    <option value="">Chọn Tỉnh/Thành</option>
                    {provinces.map(p => (
                      <option key={p.ProvinceID} value={p.ProvinceID}>{p.ProvinceName}</option>
                    ))}
                  </select>
                </div>

                {/* Quận/Huyện */}
                <div>
                  <label htmlFor="district" className="mb-2 block text-sm font-medium text-gray-900 font-sans"> Quận/Huyện * </label>
                  <select
                    id="district"
                    className="block w-full rounded-luxury border border-gray-300 bg-gray-50 p-2.5 text-sm text-gray-900 focus:border-gold focus:ring-gold outline-none"
                    value={selectedDistrict}
                    onChange={(e) => setSelectedDistrict(e.target.value)}
                    required
                    disabled={!selectedProvince}
                  >
                    <option value="">Chọn Quận/Huyện</option>
                    {districts.map(d => (
                      <option key={d.DistrictID} value={d.DistrictID}>{d.DistrictName}</option>
                    ))}
                  </select>
                </div>

                {/* Phường/Xã */}
                <div>
                  <label htmlFor="ward" className="mb-2 block text-sm font-medium text-gray-900 font-sans"> Phường/Xã * </label>
                  <select
                    id="ward"
                    className="block w-full rounded-luxury border border-gray-300 bg-gray-50 p-2.5 text-sm text-gray-900 focus:border-gold focus:ring-gold outline-none"
                    value={selectedWard}
                    onChange={(e) => setSelectedWard(e.target.value)}
                    required
                    disabled={!selectedDistrict}
                  >
                    <option value="">Chọn Phường/Xã</option>
                    {wards.map(w => (
                      <option key={w.WardCode} value={w.WardCode}>{w.WardName}</option>
                    ))}
                  </select>
                </div>
              </div>

              <div className="grid grid-cols-1 gap-4 mt-4">
                <div>
                  <label htmlFor="address" className="mb-2 block text-sm font-medium text-gray-900 font-sans"> Số nhà, tên đường * </label>
                  <input
                    type="text"
                    id="address"
                    className="block w-full rounded-luxury border border-gray-300 bg-gray-50 p-2.5 text-sm text-gray-900 focus:border-gold focus:ring-gold outline-none transition-colors"
                    placeholder="Ví dụ: Số 1 Đại Cồ Việt..."
                    required
                    value={address}
                    onChange={(e) => setAddress(e.target.value)}
                  />
                </div>
              </div>
            </div>

            {/* Payment */}
            <div className="space-y-4 rounded-luxury border border-gray-100 bg-white p-6 shadow-card">
              <h3 className="text-xl  font-semibold text-primary">Phương thức thanh toán</h3>

              <div className="grid grid-cols-1 gap-4 md:grid-cols-2">

                {/* Tiền mặt */}
                <div className={`rounded-luxury border ${paymentMethod === 'pay-uuid-cod' ? 'border-gold bg-yellow-50/50' : 'border-gray-200 bg-gray-50'} p-4 cursor-pointer transition-colors`} onClick={() => setPaymentMethod('pay-uuid-cod')}>
                  <div className="flex items-start">
                    <div className="flex h-5 items-center">
                      <input
                        id="pay-cod"
                        type="radio"
                        name="payment-method"
                        value="pay-uuid-cod"
                        className="h-4 w-4 border-gray-300 text-gold focus:ring-gold accent-gold"
                        checked={paymentMethod === 'pay-uuid-cod'}
                        onChange={(e) => setPaymentMethod(e.target.value)}
                      />
                    </div>
                    <div className="ms-4 text-sm">
                      <label htmlFor="pay-cod" className="font-medium leading-none text-gray-900 flex items-center cursor-pointer">
                        <Banknote className="w-4 h-4 mr-2 text-green-600" />
                        Thanh toán khi nhận hàng (COD)
                      </label>
                      <p className="mt-1 text-xs font-normal text-gray-500">Thanh toán bằng tiền mặt khi shipper giao tới</p>
                    </div>
                  </div>
                </div>

                {/* VNPAY */}
                <div className={`rounded-luxury border ${paymentMethod === 'pay-uuid-vnpay' ? 'border-gold bg-yellow-50/50' : 'border-gray-200 bg-gray-50'} p-4 cursor-pointer transition-colors`} onClick={() => setPaymentMethod('pay-uuid-vnpay')}>
                  <div className="flex items-start">
                    <div className="flex h-5 items-center">
                      <input
                        id="pay-vnpay"
                        type="radio"
                        name="payment-method"
                        value="pay-uuid-vnpay"
                        className="h-4 w-4 border-gray-300 text-gold focus:ring-gold accent-gold"
                        checked={paymentMethod === 'pay-uuid-vnpay'}
                        onChange={(e) => setPaymentMethod(e.target.value)}
                      />
                    </div>
                    <div className="ms-4 text-sm">
                      <label htmlFor="pay-vnpay" className="font-medium leading-none text-gray-900 flex items-center cursor-pointer">
                        <CreditCard className="w-4 h-4 mr-2 text-blue-600" />
                        VNPAY (Trực tuyến)
                      </label>
                      <p className="mt-1 text-xs font-normal text-gray-500">Thanh toán qua thẻ ATM, tài khoản ngân hàng hoặc ví VNPAY</p>
                    </div>
                  </div>
                </div>

              </div>
            </div>

          </div>

          {/* Cột phải: Order Summary */}
          <div className="mt-6 w-full space-y-6 sm:mt-8 lg:mt-0 lg:max-w-xs xl:max-w-md">
            <div className="rounded-luxury border border-gray-100 bg-white p-6 shadow-card">
              <h3 className="text-xl  font-semibold text-primary mb-4 border-b border-gray-100 pb-4">Đơn hàng của bạn</h3>

              <div className="flow-root">
                <div className="divide-y divide-gray-100">
                  {/* Danh sách SP thu gọn */}
                  <div className="py-3 space-y-3 max-h-60 overflow-y-auto pr-2 mb-2">
                    {items.map((item) => (
                      <div key={item.id} className="flex justify-between items-center text-sm font-sans">
                        <div className="flex-1 flex gap-2">
                          <span className="font-medium text-gray-900 w-6">{item.quantity}x</span>
                          <span className="text-gray-600 line-clamp-1">{item.productName} ({item.colorScheme})</span>
                        </div>
                        <span className="font-medium text-gray-900 ml-4">{formatPrice(item.price * item.quantity)}</span>
                      </div>
                    ))}
                  </div>

                  <dl className="flex items-center justify-between gap-4 py-3">
                    <dt className="text-base font-normal text-gray-500">Tạm tính</dt>
                    <dd className="text-base font-medium text-gray-900">{formatPrice(totalPrice)}</dd>
                  </dl>

                  {appliedDiscount && (
                    <dl className="flex items-center justify-between gap-4 py-3">
                      <dt className="text-base font-normal text-gray-500">
                        Giảm giá <span className="text-xs font-semibold text-green-600 ml-1">({appliedDiscount.code})</span>
                      </dt>
                      <dd className="text-base font-medium text-green-600">- {formatPrice(discountAmount)}</dd>
                    </dl>
                  )}

                  {user?.rank && vipDiscountAmount > 0 && (
                    <dl className="flex items-center justify-between gap-4 py-3">
                      <dt className="text-base font-normal text-gray-500">
                        Ưu đãi hạng {user.rank.name} ({rankDiscountPercent.toLocaleString('vi-VN')}%)
                      </dt>
                      <dd className="text-base font-medium text-green-600">- {formatPrice(vipDiscountAmount)}</dd>
                    </dl>
                  )}

                  <dl className="flex items-center justify-between gap-4 py-3">
                    <dt className="text-base font-normal text-gray-500">Phí giao hàng</dt>
                    <dd className="text-base font-medium text-green-600">
                      {user?.rank?.isFreeShipping ? (
                        <span className="inline-flex items-center gap-1"><Truck size={16} /> Miễn phí</span>
                      ) : shippingFee > 0 ? formatPrice(shippingFee) : "Đang tính..."}
                    </dd>
                  </dl>

                  <dl className="flex items-center justify-between gap-4 py-3">
                    <dt className="text-lg font-bold text-primary">Tổng cộng</dt>
                    <dd className="text-xl font-bold text-danger">{formatPrice(finalTotal)}</dd>
                  </dl>
                </div>
              </div>

              <div className="mt-6">
                <Button
                  type="submit"
                  variant="danger"
                  className="w-full flex items-center justify-center text-base h-12"
                  isLoading={isSubmitting}
                >
                  Hoàn Tất Đặt Hàng
                </Button>
              </div>
            </div>
          </div>

        </form>
      </div>
    </section>
  );
}
