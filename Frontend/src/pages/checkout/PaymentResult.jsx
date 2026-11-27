import { useState } from 'react';
import { useSearchParams, useNavigate } from 'react-router-dom';
import { CheckCircle, XCircle, Loader, ShoppingBag, RotateCcw } from 'lucide-react';
import Button from '../../components/ui/Button';
import PaymentService from '../../services/PaymentService';
import toast from 'react-hot-toast';

export default function PaymentResult() {
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();
  const [isProcessing, setIsProcessing] = useState(false);

  //search trên URL
  const responseCode = searchParams.get('vnp_ResponseCode');
  const orderId = searchParams.get('vnp_TxnRef');
  const amount = searchParams.get('vnp_Amount');
  
  const isSuccess = responseCode === '00';

  const handleRetryPayment = async () => {
    if (!orderId || !amount) {
      toast.error("Không tìm thấy thông tin đơn hàng để thanh toán lại.");
      return;
    }
    
    try {
      setIsProcessing(true);
      // Chia 100 vì vnp_Amount đang nhân 100
      const actualAmount = Number(amount) / 100;
      const res = await PaymentService.createPaymentUrl(orderId, actualAmount);
      
      if (res.success) {
        window.location.href = res.data;
      } else {
        toast.error("Không thể tạo URL thanh toán. Vui lòng thử lại sau.");
      }
    } catch (error) {
      console.error("Lỗi khi tạo URL thanh toán:", error);
      toast.error("Đã xảy ra lỗi hệ thống.");
    } finally {
      setIsProcessing(false);
    }
  };

  return (
    <div className="min-h-screen bg-gray-50 flex items-center justify-center p-4">
      <div className="max-w-md w-full bg-white rounded-2xl shadow-xl overflow-hidden p-8 text-center space-y-8">
        
        {/* Header Icon */}
        <div className="flex justify-center">
          {isSuccess ? (
            <div className="w-24 h-24 bg-green-100 rounded-full flex items-center justify-center">
              <CheckCircle className="w-12 h-12 text-green-500" />
            </div>
          ) : (
            <div className="w-24 h-24 bg-red-100 rounded-full flex items-center justify-center">
              <XCircle className="w-12 h-12 text-red-500" />
            </div>
          )}
        </div>

        {/* Status Text */}
        <div className="space-y-2">
          <h2 className="text-3xl font-bold text-gray-900">
            {isSuccess ? 'Thanh toán thành công!' : 'Thanh toán thất bại'}
          </h2>
          <p className="text-gray-500">
            {isSuccess 
              ? 'Cảm ơn bạn đã mua sắm. Đơn hàng của bạn đang được xử lý.' 
              : 'Giao dịch của bạn đã bị hủy hoặc xảy ra lỗi trong quá trình thanh toán.'}
          </p>
          <p className="text-sm text-gray-400 font-mono mt-2">
            Mã đơn hàng: {orderId}
          </p>
        </div>

        {/* Actions */}
        <div className="space-y-4 pt-4 border-t border-gray-100">
          {isSuccess ? (
            <Button 
              className="w-full flex items-center justify-center space-x-2"
              onClick={() => navigate('/orders')}
            >
              <ShoppingBag className="w-5 h-5" />
              <span>Xem đơn hàng của tôi</span>
            </Button>
          ) : (
            <>
              <Button 
                className="w-full flex items-center justify-center space-x-2"
                onClick={handleRetryPayment}
                disabled={isProcessing}
              >
                {isProcessing ? (
                  <Loader className="w-5 h-5 animate-spin" />
                ) : (
                  <RotateCcw className="w-5 h-5" />
                )}
                <span>{isProcessing ? 'Đang xử lý...' : 'Thanh toán lại'}</span>
              </Button>
              <Button 
                variant="outline"
                className="w-full flex items-center justify-center"
                onClick={() => navigate('/orders')}
              >
                Trở về danh sách đơn hàng
              </Button>
            </>
          )}
        </div>
      </div>
    </div>
  );
}
